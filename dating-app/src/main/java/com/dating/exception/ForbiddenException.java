package com.dating.exception;

import org.springframework.http.HttpStatus;

/** Пользователь аутентифицирован, но не имеет права выполнять это действие (HTTP 403). */
public class ForbiddenException extends ApiException {

    /**
     * Создаёт исключение с сообщением.
     *
     * @param message сообщение для клиента
     */
    public ForbiddenException(String message) {
        super(HttpStatus.FORBIDDEN, message);
    }
}
