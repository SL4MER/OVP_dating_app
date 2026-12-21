package com.dating.exception;

import org.springframework.http.HttpStatus;

/** The caller is authenticated but is not allowed to perform this action (HTTP 403). */
public class ForbiddenException extends ApiException {

    public ForbiddenException(String message) {
        super(HttpStatus.FORBIDDEN, message);
    }
}
