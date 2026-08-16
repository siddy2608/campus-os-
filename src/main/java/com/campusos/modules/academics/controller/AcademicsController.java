package com.campusos.modules.academics.controller;

import com.campusos.common.response.ApiResponse;
import com.campusos.modules.academics.mysql.entity.AcademicProgram;
import com.campusos.modules.academics.service.AcademicsService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/academics")
@RequiredArgsConstructor
public class AcademicsController {

    private final AcademicsService academicsService;

    @GetMapping("/programs")
    public ResponseEntity<ApiResponse<List<AcademicProgram>>> listPrograms() {
        return ResponseEntity.ok(ApiResponse.success("Academic programs loaded", academicsService.listPrograms()));
    }

    @GetMapping("/programs/{code}")
    public ResponseEntity<ApiResponse<AcademicProgram>> getProgramByCode(@PathVariable String code) {
        return ResponseEntity.ok(ApiResponse.success("Academic program loaded", academicsService.getProgramByCode(code)));
    }
}
