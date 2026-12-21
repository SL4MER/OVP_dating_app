package com.dating.dto;

/**
 * Ответ эндпоинтов загрузки аватара и картинки новости: {@code {"path": "/uploads/..."}}.
 *
 * @param path URL-путь к сохранённому файлу
 */
public record UploadResponse(String path) {
}
