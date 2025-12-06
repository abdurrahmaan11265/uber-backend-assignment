package com.abdur.uber.exception;

public class InvalidOperationException extends RuntimeException {

    public InvalidOperationException(String message) {
        super(message);
    }

    public InvalidOperationException(String operation, String reason) {
        super(String.format("Cannot perform '%s': %s", operation, reason));
    }
}
