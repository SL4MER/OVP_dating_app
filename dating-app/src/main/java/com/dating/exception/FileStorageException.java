package com.dating.exception;

import org.springframework.http.HttpStatus;

/** Загруженный файл не удалось записать на диск (HTTP 500). */
public class FileStorageException extends ApiException {

    /**
     * Создаёт исключение с сообщением и первопричиной.
     *
     * @param message сообщение для клиента
     * @param cause исходное исключение ввода-вывода
     */
    public FileStorageException(String message, Throwable cause) {
        super(HttpStatus.INTERNAL_SERVER_ERROR, message, cause);
    }
}
