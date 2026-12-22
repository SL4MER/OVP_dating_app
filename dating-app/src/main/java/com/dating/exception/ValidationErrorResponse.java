package com.dating.exception;

import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * JSON-тело ответа при ошибке проверки запроса: {@code {timestamp, status, errors}}.
 *
 * @param timestamp время формирования ответа
 * @param status числовой код HTTP-статуса (400)
 * @param errors сообщения об ошибках по именам полей
 */
public record ValidationErrorResponse(LocalDateTime timestamp, int status, Map<String, String> errors) {

    /**
     * Создаёт ответ со статусом 400 и текущим временем.
     *
     * @param errors сообщения об ошибках по именам полей
     * @return готовый ответ об ошибке проверки
     */
    public static ValidationErrorResponse of(Map<String, String> errors) {
        return new ValidationErrorResponse(LocalDateTime.now(), HttpStatus.BAD_REQUEST.value(), errors);
    }
}
