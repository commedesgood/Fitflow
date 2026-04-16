package com.fitflow.backend.exception;

public class CustomException extends RuntimeException {
    public CustomException(String message) {
        super(message);
    }
}