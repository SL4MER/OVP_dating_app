package com.dating.exception;

import org.springframework.http.HttpStatus;

/** Запрошенная сущность не существует (HTTP 404). */
public class ResourceNotFoundException extends ApiException {

    /**
     * Создаёт исключение с сообщением.
     *
     * @param message сообщение для клиента
     */
    public ResourceNotFoundException(String message) {
        super(HttpStatus.NOT_FOUND, message);
    }
}
