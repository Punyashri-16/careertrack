package com.careertrack.exception;

import org.springframework.http.HttpStatus;

public class UnauthorizedAccessException extends CareerTrackException {

    public UnauthorizedAccessException(String message) {
        super(message, HttpStatus.FORBIDDEN);
    }
}
