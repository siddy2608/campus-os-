package com.campusos.files.service;

import com.campusos.common.exception.ApiException;
import com.campusos.common.exception.ResourceNotFoundException;
import com.campusos.files.entity.StoredFile;
import com.campusos.files.repository.StoredFileRepository;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class FileStorageService {

    private static final Set<String> ALLOWED_TYPES = Set.of("application/pdf", "image/jpeg", "image/png");

    private final StoredFileRepository storedFileRepository;

    @Value("${campusos.uploads.directory}")
    private Path uploadDirectory;

    @Value("${campusos.uploads.max-bytes}")
    private long maxBytes;

    public StoredFile store(MultipartFile file, String ownerEmail) {
        if (file.isEmpty() || file.getSize() > maxBytes) {
            throw new ApiException("File must be non-empty and no larger than " + maxBytes + " bytes");
        }
        if (!ALLOWED_TYPES.contains(file.getContentType())) {
            throw new ApiException("Only PDF, JPG, and PNG files are allowed");
        }
        try {
            Files.createDirectories(uploadDirectory);
            String safeOriginal = file.getOriginalFilename() == null ? "upload" : file.getOriginalFilename().replaceAll("[^A-Za-z0-9._-]", "_");
            String storedName = UUID.randomUUID() + "-" + safeOriginal;
            file.transferTo(uploadDirectory.resolve(storedName));
            StoredFile storedFile = new StoredFile();
            storedFile.setOwnerEmail(ownerEmail);
            storedFile.setOriginalFilename(safeOriginal);
            storedFile.setStoredFilename(storedName);
            storedFile.setContentType(file.getContentType());
            storedFile.setSizeBytes(file.getSize());
            return storedFileRepository.save(storedFile);
        } catch (IOException ex) {
            throw new ApiException("Unable to store uploaded file");
        }
    }

    public StoredFile metadata(Long id) {
        return storedFileRepository.findById(id).orElseThrow(() -> ResourceNotFoundException.of("File", id));
    }

    public Resource resource(StoredFile file) {
        try {
            return new UrlResource(uploadDirectory.resolve(file.getStoredFilename()).toUri());
        } catch (IOException ex) {
            throw new ApiException("Unable to read file");
        }
    }
}
