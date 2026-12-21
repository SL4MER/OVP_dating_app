package com.dating.exception;

import org.springframework.http.HttpStatus;

/** The client sent too many requests / failed attempts in a short time (HTTP 429). */
public class TooManyRequestsException extends ApiException {

    public TooManyRequestsException(String message) {
        super(HttpStatus.TOO_MANY_REQUESTS, message);
    }
}
