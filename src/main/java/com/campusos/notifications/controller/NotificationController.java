package com.campusos.notifications.controller;

import com.campusos.admin.mongo.document.NotificationLog;
import com.campusos.common.response.ApiResponse;
import com.campusos.notifications.dto.TestNotificationRequest;
import com.campusos.notifications.service.NotificationService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
public class NotificationController {

    private final NotificationService notificationService;

    @PostMapping("/test")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> sendTest(@Valid @RequestBody TestNotificationRequest request) {
        notificationService.sendEmail(request.recipient(), request.subject(), request.message());
        return ResponseEntity.ok(ApiResponse.success("Test notification queued", null));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<NotificationLog>>> history(Principal principal) {
        return ResponseEntity.ok(ApiResponse.success("Notifications loaded", notificationService.history(principal.getName())));
    }
}
