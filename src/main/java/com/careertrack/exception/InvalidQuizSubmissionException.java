package com.careertrack.exception;

import org.springframework.http.HttpStatus;

public class InvalidQuizSubmissionException extends CareerTrackException {

    public InvalidQuizSubmissionException(String message) {
        super(message, HttpStatus.BAD_REQUEST);
    }
}
