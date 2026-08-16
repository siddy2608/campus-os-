package com.campusos.notifications.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record TestNotificationRequest(
        @NotBlank @Email String recipient,
        @NotBlank String subject,
        @NotBlank String message
) {
}
