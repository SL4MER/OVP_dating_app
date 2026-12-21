package com.dating.exception;

import org.springframework.http.HttpStatus;

/** The request would create a duplicate of something that must be unique (HTTP 409). */
public class DuplicateResourceException extends ApiException {

    public DuplicateResourceException(String message) {
        super(HttpStatus.CONFLICT, message);
    }
}
