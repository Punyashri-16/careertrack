package com.careertrack.exception;

import org.springframework.http.HttpStatus;

/**
 * Base runtime exception for domain-specific errors in CareerTrack.
 * Enables polymorphic handling in {@link GlobalExceptionHandler}.
 */
public abstract class CareerTrackException extends RuntimeException {

    private final HttpStatus status;

    protected CareerTrackException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    protected CareerTrackException(String message, HttpStatus status, Throwable cause) {
        super(message, cause);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
