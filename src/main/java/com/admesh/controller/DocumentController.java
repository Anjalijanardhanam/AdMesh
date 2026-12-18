package com.admesh.controller;

import com.admesh.model.AdmissionApplication;
import com.admesh.repository.AdmissionApplicationRepository;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Controller
public class DocumentController {

    private final AdmissionApplicationRepository repository;

    public DocumentController(AdmissionApplicationRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/admin/documents/{id}")
    public ResponseEntity<Resource> downloadDocument(@PathVariable Long id) {

        try {
            AdmissionApplication application = repository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Application not found"));

            Path directory = Paths.get("uploads").toAbsolutePath().normalize();

            Path file = directory.resolve(application.getDocumentPath())
                    .normalize();

            if (!file.startsWith(directory) || !Files.exists(file)) {
                return ResponseEntity.notFound().build();
            }

            Resource resource = new FileSystemResource(file);

            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_OCTET_STREAM)
                    .header(
                            HttpHeaders.CONTENT_DISPOSITION,
                            ContentDisposition.attachment()
                                    .filename(application.getDocumentFileName())
                                    .build().toString()
                    )
                    .body(resource);

        } catch (Exception e) {
            return ResponseEntity.notFound().build();
        }
    }
}