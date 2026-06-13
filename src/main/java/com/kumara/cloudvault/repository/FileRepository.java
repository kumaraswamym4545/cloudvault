package com.kumara.cloudvault.repository;

import com.kumara.cloudvault.entity.FileMetadata;
import org.springframework.data.jpa.repository.JpaRepository;

public interface FileRepository
        extends JpaRepository<FileMetadata, Long> {
}