package com.campusos.modules.admissions.service;

import com.campusos.common.event.DomainEvent;
import com.campusos.common.event.DomainEventPublisher;
import com.campusos.common.exception.ResourceNotFoundException;
import com.campusos.common.validation.FormDataSanitizer;
import com.campusos.modules.admissions.dto.ApplicationResponse;
import com.campusos.modules.admissions.dto.CreateApplicationRequest;
import com.campusos.modules.admissions.dto.ProgramResponse;
import com.campusos.modules.admissions.mysql.entity.Applicant;
import com.campusos.modules.admissions.mysql.entity.Application;
import com.campusos.modules.admissions.mysql.entity.ApplicationStatus;
import com.campusos.modules.admissions.mysql.entity.EntranceScore;
import com.campusos.modules.admissions.mysql.entity.Program;
import com.campusos.modules.admissions.mysql.entity.SeatAllocation;
import com.campusos.modules.admissions.mysql.repository.ApplicantRepository;
import com.campusos.modules.admissions.mysql.repository.ApplicationRepository;
import com.campusos.modules.admissions.mysql.repository.EntranceScoreRepository;
import com.campusos.modules.admissions.mysql.repository.ProgramRepository;
import com.campusos.modules.admissions.mysql.repository.SeatAllocationRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdmissionService {

    private final ApplicantRepository applicantRepository;
    private final ProgramRepository programRepository;
    private final ApplicationRepository applicationRepository;
    private final EntranceScoreRepository entranceScoreRepository;
    private final SeatAllocationRepository seatAllocationRepository;
    private final AdmissionEventService admissionEventService;
    private final AdmissionFormService admissionFormService;
    private final FormDataSanitizer formDataSanitizer;
    private final DomainEventPublisher domainEventPublisher;

    // Creates a new admission application.
    // Relational data and outbox events are written in the same MySQL transaction.
    // MongoDB form data is saved on a best-effort basis.
    @Transactional
    public ApplicationResponse createApplication(CreateApplicationRequest request) {
        Program program = programRepository.findById(request.programId())
                .orElseThrow(() -> ResourceNotFoundException.of("Program", request.programId()));

        Applicant applicant = applicantRepository.save(Applicant.builder()
                .firstName(request.applicant().firstName())
                .lastName(request.applicant().lastName())
                .email(request.applicant().email())
                .phone(request.applicant().phone())
                .dateOfBirth(request.applicant().dateOfBirth())
                .build());

        BigDecimal score = request.entranceScore().score();
        Application application = applicationRepository.save(Application.builder()
                .applicationNumber("APP-" + Instant.now().toEpochMilli())
                .applicant(applicant)
                .program(program)
                .status(ApplicationStatus.SUBMITTED)
                .meritScore(score)
                .submittedAt(Instant.now())
                .build());

        EntranceScore entranceScore = entranceScoreRepository.save(EntranceScore.builder()
                .application(application)
                .examName(request.entranceScore().examName())
                .score(score)
                .rank(request.entranceScore().rank())
                .build());

        SeatAllocation seatAllocation = seatAllocationRepository.save(SeatAllocation.builder()
                .application(application)
                .roundNumber(0)
                .category("UNASSIGNED")
                .allocated(false)
                .build());

        application.setEntranceScore(entranceScore);
        application.setSeatAllocation(seatAllocation);

        // Domain event → written to outbox inside this transaction (atomic with MySQL writes)
        publishApplicationCreatedEvent(application);

        // MongoDB form data — best-effort; not part of the JTA transaction.
        // If MongoDB is unavailable the MySQL row and outbox event are still committed.
        try {
            admissionFormService.saveFormSubmission(
                    application.getId().toString(),
                    program.getCode(),
                    formDataSanitizer.sanitize(request.formData()));
        } catch (RuntimeException ex) {
            log.warn("MongoDB form save failed for application {}: {} — relational data committed successfully",
                    application.getId(), ex.getMessage());
        }

        return toResponse(application);
    }

    @Transactional(readOnly = true)
    public ApplicationResponse getApplication(Long id) {
        return applicationRepository.findDetailedById(id)
                .map(this::toResponse)
                .orElseThrow(() -> ResourceNotFoundException.of("Application", id));
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> listApplications() {
        return applicationRepository.findAllByOrderBySubmittedAtDesc().stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<ProgramResponse> listPrograms() {
        return programRepository.findAll().stream()
                .map(program -> new ProgramResponse(
                        program.getId(),
                        program.getCode(),
                        program.getName(),
                        program.getLevel(),
                        program.getDurationSemesters(),
                        program.getDepartment().getCode(),
                        program.getDepartment().getName()
                ))
                .toList();
    }

    // Write outbox event to guarantee RabbitMQ delivery
    private void publishApplicationCreatedEvent(Application application) {
        Map<String, Object> payload = Map.of(
                "applicationId",     application.getId(),
                "applicationNumber", application.getApplicationNumber(),
                "applicantName",     application.getApplicant().fullName(),
                "programCode",       application.getProgram().getCode(),
                "status",            application.getStatus().name()
        );
        admissionEventService.record("STUDENT_APPLICATION_CREATED", application.getId().toString(), payload);
        domainEventPublisher.publish(new DomainEvent(
                "STUDENT_APPLICATION_CREATED",
                "ADMISSION",
                application.getId().toString(),
                payload,
                Instant.now()
        ));
    }

    private ApplicationResponse toResponse(Application application) {
        EntranceScore entranceScore = application.getEntranceScore();
        Program program = application.getProgram();
        return new ApplicationResponse(
                application.getId(),
                application.getApplicationNumber(),
                application.getApplicant().fullName(),
                application.getApplicant().getEmail(),
                program.getId(),
                program.getCode(),
                program.getName(),
                program.getDepartment().getCode(),
                application.getStatus().name(),
                application.getMeritScore(),
                application.getSubmittedAt(),
                entranceScore == null ? null : entranceScore.getExamName(),
                entranceScore == null ? null : entranceScore.getRank(),
                Map.of(
                        "self", "/api/admissions/applications/" + application.getId(),
                        "form", "/api/admissions/applications/" + application.getId() + "/form"
                )
        );
    }
}
