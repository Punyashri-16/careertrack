package com.careertrack.exception;

import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends CareerTrackException {

    public ResourceNotFoundException(String message) {
        super(message, HttpStatus.NOT_FOUND);
    }
}
