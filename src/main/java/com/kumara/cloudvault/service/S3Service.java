package com.kumara.cloudvault.service;

import com.kumara.cloudvault.entity.FileMetadata;
import com.kumara.cloudvault.repository.FileRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.UUID;

@Service
public class S3Service {

    private final S3Client s3Client;
    private final FileRepository fileRepository;

    @Value("${aws.bucket-name}")
    private String bucketName;

    public S3Service(S3Client s3Client,
                     FileRepository fileRepository) {
        this.s3Client = s3Client;
        this.fileRepository = fileRepository;
    }

    public String uploadFile(MultipartFile file)
            throws IOException {

        String fileName =
                UUID.randomUUID() + "_"
                        + file.getOriginalFilename();

        PutObjectRequest putObjectRequest =
                PutObjectRequest.builder()
                        .bucket(bucketName)
                        .key(fileName)
                        .contentType(file.getContentType())
                        .build();

        s3Client.putObject(
                putObjectRequest,
                RequestBody.fromBytes(
                        file.getBytes()
                )
        );

        String fileUrl =
                "https://" + bucketName
                        + ".s3.amazonaws.com/"
                        + fileName;

        FileMetadata metadata =
                new FileMetadata();

        metadata.setFileName(
                file.getOriginalFilename());

        metadata.setS3Key(fileName); // IMPORTANT

        metadata.setFileUrl(fileUrl);

        metadata.setFileSize(
                file.getSize());

        metadata.setUploadTime(
                LocalDateTime.now());

        fileRepository.save(metadata);

        return fileUrl;
    }

    public List<FileMetadata> getAllFiles() {
        return fileRepository.findAll();
    }

    public void deleteFile(Long id) {

        FileMetadata file =
                fileRepository.findById(id)
                        .orElseThrow(() ->
                                new NoSuchElementException(
                                        "File not found"));

        DeleteObjectRequest request =
                DeleteObjectRequest.builder()
                        .bucket(bucketName)
                        .key(file.getS3Key()) // USE STORED KEY
                        .build();

        s3Client.deleteObject(request);

        fileRepository.delete(file);
    }
    public FileMetadata getFileById(Long id) {

        return fileRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("File not found"));
    }
}