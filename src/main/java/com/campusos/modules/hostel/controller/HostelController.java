package com.campusos.modules.hostel.controller;

import com.campusos.common.response.ApiResponse;
import com.campusos.modules.hostel.service.HostelService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/hostel")
@RequiredArgsConstructor
public class HostelController {

    private final HostelService hostelService;

    @GetMapping("/status")
    public ResponseEntity<ApiResponse<String>> status() {
        return ResponseEntity.ok(ApiResponse.success("Hostel status", hostelService.moduleStatus()));
    }
}
