package com.careertrack.exception;

import org.springframework.http.HttpStatus;

public class FileStorageException extends CareerTrackException {

    public FileStorageException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }

    public FileStorageException(String message, Throwable cause) {
        super(message, HttpStatus.INTERNAL_SERVER_ERROR, cause);
    }
}
