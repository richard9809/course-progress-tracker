package com.courseprogress.error;

/** Rule violation such as duplicate enrollment or not enrolled. Rendered as a 409 ProblemDetail; the message is shown to users as-is. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
