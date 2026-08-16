package com.campusos.modules.admissions.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

public record CreateApplicationRequest(
        @Valid @NotNull ApplicantInfo applicant,
        @NotNull Long programId,
        @Valid @NotNull EntranceScoreInfo entranceScore,
        Map<String, Object> formData
) {

    public record ApplicantInfo(
            @NotBlank @Size(max = 80) String firstName,
            @NotBlank @Size(max = 80) String lastName,
            @NotBlank @Email @Size(max = 160) String email,
            @Size(max = 30) String phone,
            LocalDate dateOfBirth
    ) {
    }

    public record EntranceScoreInfo(
            @NotBlank @Size(max = 80) String examName,
            @NotNull @DecimalMin("0.00") BigDecimal score,
            Integer rank
    ) {
    }
}
