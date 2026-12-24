package com.aegaa.shampoo.exception;

/** Base exception for all API-related errors. */
public class ApiException extends RuntimeException {
    private final int httpStatus;

    public ApiException(String message, int httpStatus) {
        super(message);
        this.httpStatus = httpStatus;
    }

    public int getHttpStatus() {
        return httpStatus;
    }
}