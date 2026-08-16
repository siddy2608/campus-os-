package com.campusos.modules.admissions.dto;

public record ProgramResponse(
        Long id,
        String code,
        String name,
        String level,
        Integer durationSemesters,
        String departmentCode,
        String departmentName
) {
}
