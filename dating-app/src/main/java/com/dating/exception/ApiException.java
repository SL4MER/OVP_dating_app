package com.dating.exception;

import org.springframework.http.HttpStatus;

/**
 * Base class for errors that map directly to an HTTP status code.
 * The message is returned to the API client, so it must be user-friendly.
 */
public abstract class ApiException extends RuntimeException {

    private final HttpStatus status;

    protected ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    protected ApiException(HttpStatus status, String message, Throwable cause) {
        super(message, cause);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
