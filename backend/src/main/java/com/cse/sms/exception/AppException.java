package com.cse.sms.exception;

/** Base type for expected application errors handled by GlobalExceptionHandler. */
public abstract class AppException extends RuntimeException {

    protected AppException(String message) {
        super(message);
    }
}
