package com.campusos.modules.admissions.controller;

import com.campusos.admin.service.AuditService;
import com.campusos.auth.entity.User;
import com.campusos.auth.repository.UserRepository;
import com.campusos.common.exception.ApiException;
import com.campusos.common.response.ApiResponse;
import com.campusos.modules.admissions.dto.ApplicationResponse;
import com.campusos.modules.admissions.dto.CreateApplicationRequest;
import com.campusos.modules.admissions.dto.ProgramResponse;
import com.campusos.modules.admissions.mongo.document.AdmissionFormSubmission;
import com.campusos.modules.admissions.service.AdmissionFormService;
import com.campusos.modules.admissions.service.AdmissionService;
import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import java.security.Principal;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admissions")
@RequiredArgsConstructor
public class AdmissionController {

    private final AdmissionService admissionService;
    private final AdmissionFormService admissionFormService;
    private final AuditService auditService;
    private final UserRepository userRepository;

    // Creates a new admission application.
    // Core writes are handled by the service.
    // Audit logging happens here to capture HTTP context (IP, User-Agent).
    @PostMapping("/applications")
    @PreAuthorize("hasAnyRole('ADMIN','FACULTY')")
    public ResponseEntity<ApiResponse<ApplicationResponse>> createApplication(
            @Valid @RequestBody CreateApplicationRequest request,
            Principal principal,
            HttpServletRequest servletRequest) {

        // All core writes (MySQL + outbox + MongoDB) happen inside the service
        ApplicationResponse application = admissionService.createApplication(request);

        // Audit is best-effort; requires HTTP context so it stays in the controller
        User actor = userRepository.findByEmail(principal.getName())
                .orElseThrow(() -> new ApiException("Actor not found"));
        auditService.record(actor, "CREATE", "Application", application.id().toString(), null,
                Map.of(
                        "applicationNumber", application.applicationNumber(),
                        "applicantEmail",    application.applicantEmail(),
                        "programCode",       application.programCode(),
                        "status",            application.status()
                ),
                servletRequest);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Application created", application));
    }

    @GetMapping("/applications")
    public ResponseEntity<ApiResponse<List<ApplicationResponse>>> listApplications() {
        return ResponseEntity.ok(ApiResponse.success("Applications loaded", admissionService.listApplications()));
    }

    @GetMapping("/programs")
    public ResponseEntity<ApiResponse<List<ProgramResponse>>> listPrograms() {
        return ResponseEntity.ok(ApiResponse.success("Programs loaded", admissionService.listPrograms()));
    }

    @GetMapping("/applications/{id}")
    public ResponseEntity<ApiResponse<ApplicationResponse>> getApplication(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Application loaded", admissionService.getApplication(id)));
    }

    @GetMapping("/applications/{id}/form")
    public ResponseEntity<ApiResponse<AdmissionFormSubmission>> getFormSubmission(@PathVariable Long id) {
        AdmissionFormSubmission form = admissionFormService.getFormSubmissionByApplicationId(id.toString());
        return ResponseEntity.ok(ApiResponse.success("Admission form loaded", form));
    }
}
