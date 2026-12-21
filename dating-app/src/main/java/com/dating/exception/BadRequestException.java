package com.dating.exception;

import org.springframework.http.HttpStatus;

/** The request is syntactically fine but contains an invalid value (HTTP 400). */
public class BadRequestException extends ApiException {

    public BadRequestException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }
}
