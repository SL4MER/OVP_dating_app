package com.dating.exception;

import org.springframework.http.HttpStatus;

/** Клиент отправил слишком много запросов или неудачных попыток за короткое время (HTTP 429). */
public class TooManyRequestsException extends ApiException {

    /**
     * Создаёт исключение с сообщением.
     *
     * @param message сообщение для клиента
     */
    public TooManyRequestsException(String message) {
        super(HttpStatus.TOO_MANY_REQUESTS, message);
    }
}
