package com.dating.exception;

import org.springframework.http.HttpStatus;

/** An uploaded file could not be written to disk (HTTP 500). */
public class FileStorageException extends ApiException {

    public FileStorageException(String message, Throwable cause) {
        super(HttpStatus.INTERNAL_SERVER_ERROR, message, cause);
    }
}
