package com.kumara.cloudvault.entity;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "files")
@Data
public class FileMetadata {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String fileName;

    private String s3Key;     // NEW FIELD

    @Column(length = 1000)
    private String fileUrl;

    private Long fileSize;

    private LocalDateTime uploadTime;
    public String getFormattedSize() {

        double sizeInMB = fileSize / (1024.0 * 1024.0);

        return String.format("%.2f MB", sizeInMB);
    }
}