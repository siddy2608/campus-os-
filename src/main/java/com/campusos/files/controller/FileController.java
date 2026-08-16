package com.campusos.files.controller;

import com.campusos.common.response.ApiResponse;
import com.campusos.files.entity.StoredFile;
import com.campusos.files.service.FileStorageService;
import java.security.Principal;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {

    private final FileStorageService fileStorageService;

    @PostMapping("/upload")
    public ResponseEntity<ApiResponse<StoredFile>> upload(@RequestParam MultipartFile file, Principal principal) {
        return ResponseEntity.ok(ApiResponse.success("File uploaded", fileStorageService.store(file, principal.getName())));
    }

    @GetMapping("/{fileId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Resource> download(@PathVariable Long fileId) {
        StoredFile file = fileStorageService.metadata(fileId);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + file.getOriginalFilename() + "\"")
                .header(HttpHeaders.CONTENT_TYPE, file.getContentType())
                .body(fileStorageService.resource(file));
    }
}
