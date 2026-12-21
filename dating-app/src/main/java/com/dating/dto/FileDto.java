package com.dating.dto;

import com.dating.entity.FileEntity;

import java.time.LocalDateTime;

/**
 * Публичное представление загруженного файла (без сведений о владельце).
 *
 * @param id         идентификатор файла
 * @param fileName   исходное имя файла
 * @param filePath   URL-путь, по которому файл доступен (начинается с {@code /uploads/})
 * @param fileType   MIME-тип файла
 * @param fileSize   размер файла в байтах
 * @param uploadedAt время загрузки
 */
public record FileDto(
        Long id,
        String fileName,
        String filePath,
        String fileType,
        Long fileSize,
        LocalDateTime uploadedAt) {

    /**
     * Создаёт DTO по сущности загруженного файла.
     *
     * @param file сущность файла
     * @return описание файла без сведений о владельце
     */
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
