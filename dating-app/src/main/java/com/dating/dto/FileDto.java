package com.dating.dto;

import com.dating.entity.FileEntity;

import java.time.LocalDateTime;

/** Public representation of an uploaded file (no owner details). */
public record FileDto(
        Long id,
        String fileName,
        String filePath,
        String fileType,
        Long fileSize,
        LocalDateTime uploadedAt) {

    public static FileDto from(FileEntity file) {
        return new FileDto(
                file.getId(),
                file.getFileName(),
                file.getFilePath(),
                file.getFileType(),
                file.getFileSize(),
                file.getUploadedAt());
    }
}
