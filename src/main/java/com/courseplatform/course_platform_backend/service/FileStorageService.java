package com.courseplatform.course_platform_backend.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Service
public class FileStorageService {

    private final Path uploadPath;

    public FileStorageService(
            @Value("${app.file.upload-dir}") String uploadDir) {
        this.uploadPath = Paths.get(uploadDir)
                .toAbsolutePath()
                .normalize();
    }

    public String storePdf(MultipartFile file) throws IOException {
        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please select a PDF file");
        }

        String originalName = file.getOriginalFilename();
        if (originalName == null ||
                !originalName.toLowerCase().endsWith(".pdf")) {
            throw new IllegalArgumentException("Only PDF files are allowed");
        }

        if (file.getSize() > 20 * 1024 * 1024) {
            throw new IllegalArgumentException(
                    "PDF size must not exceed 20 MB");
        }

        Files.createDirectories(uploadPath);

        String storedName = UUID.randomUUID() + ".pdf";
        Path target = uploadPath.resolve(storedName).normalize();

        if (!target.startsWith(uploadPath)) {
            throw new IOException("Invalid file path");
        }

        Files.copy(file.getInputStream(), target);
        return target.toString();
    }
}

