package com.dating.exception;

import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

/**
 * JSON-тело ответа для любой ошибки: {@code {timestamp, status, message}}.
 *
 * @param timestamp время формирования ответа
 * @param status числовой код HTTP-статуса
 * @param message сообщение об ошибке
 */
public record ErrorResponse(LocalDateTime timestamp, int status, String message) {

    /**
     * Создаёт ответ об ошибке с текущим временем.
     *
     * @param status HTTP-статус
     * @param message сообщение об ошибке
     * @return готовый ответ об ошибке
     */
    public static ErrorResponse of(HttpStatus status, String message) {
        return new ErrorResponse(LocalDateTime.now(), status.value(), message);
    }
}
