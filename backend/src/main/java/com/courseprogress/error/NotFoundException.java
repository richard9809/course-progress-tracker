package com.courseprogress.error;

/** Unknown Student, Course or Lesson. Rendered as a 404 ProblemDetail; the message is shown to users as-is. */
public class NotFoundException extends RuntimeException {

    public NotFoundException(String message) {
        super(message);
    }
}
