package com.dating.exception;

import org.springframework.http.HttpStatus;

/** Запрос создал бы дубликат того, что должно быть уникальным (HTTP 409). */
public class DuplicateResourceException extends ApiException {

    /**
     * Создаёт исключение с сообщением.
     *
     * @param message сообщение для клиента
     */
    public DuplicateResourceException(String message) {
        super(HttpStatus.CONFLICT, message);
    }
}
