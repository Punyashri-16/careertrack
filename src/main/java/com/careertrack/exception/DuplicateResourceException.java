package com.careertrack.exception;

import org.springframework.http.HttpStatus;

public class DuplicateResourceException extends CareerTrackException {

    public DuplicateResourceException(String message) {
        super(message, HttpStatus.CONFLICT);
    }
}
