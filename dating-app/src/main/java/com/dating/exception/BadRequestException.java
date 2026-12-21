package com.dating.exception;

import org.springframework.http.HttpStatus;

/** Запрос корректен по форме, но содержит недопустимое значение (HTTP 400). */
public class BadRequestException extends ApiException {

    /**
     * Создаёт исключение с сообщением.
     *
     * @param message сообщение для клиента
     */
    public BadRequestException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }
}
