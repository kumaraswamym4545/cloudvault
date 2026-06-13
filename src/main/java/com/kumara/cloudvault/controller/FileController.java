package com.kumara.cloudvault.controller;

import com.kumara.cloudvault.service.S3Service;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.kumara.cloudvault.entity.FileMetadata;
import java.util.List;

import java.io.IOException;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import java.io.IOException;

@RestController
@RequestMapping("/api/files")
@CrossOrigin("*")
public class FileController {

    private final S3Service s3Service;

    public FileController(S3Service s3Service) {
        this.s3Service = s3Service;
    }

    @PostMapping("/upload")
    public String uploadFile(
            @RequestParam("file") MultipartFile file
    ) throws IOException {

        return s3Service.uploadFile(file);
    }
    @GetMapping
    public List<FileMetadata> getAllFiles() {
        return s3Service.getAllFiles();
    }
    @DeleteMapping("/{id}")
    public String deleteFile(@PathVariable Long id) {

        s3Service.deleteFile(id);

        return "File deleted successfully";
    }
    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> downloadFile(
            @PathVariable Long id) throws IOException {

        FileMetadata file = s3Service.getFileById(id);

        UrlResource resource =
                new UrlResource(file.getFileUrl());

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" +
                                file.getFileName() + "\"")
                .body(resource);
    }
}