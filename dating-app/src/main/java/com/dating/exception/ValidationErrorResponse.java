package com.dating.exception;

import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;
import java.util.Map;

/** JSON body returned when request validation fails: {@code {timestamp, status, errors}}. */
public record ValidationErrorResponse(LocalDateTime timestamp, int status, Map<String, String> errors) {

    public static ValidationErrorResponse of(Map<String, String> errors) {
        return new ValidationErrorResponse(LocalDateTime.now(), HttpStatus.BAD_REQUEST.value(), errors);
    }
}
