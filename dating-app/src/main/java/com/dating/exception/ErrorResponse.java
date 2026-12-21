package com.dating.exception;

import org.springframework.http.HttpStatus;

import java.time.LocalDateTime;

/** JSON body returned for every error: {@code {timestamp, status, message}}. */
public record ErrorResponse(LocalDateTime timestamp, int status, String message) {

    public static ErrorResponse of(HttpStatus status, String message) {
        return new ErrorResponse(LocalDateTime.now(), status.value(), message);
    }
}
