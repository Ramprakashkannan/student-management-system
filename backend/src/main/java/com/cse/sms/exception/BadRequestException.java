package com.cse.sms.exception;

/** Thrown for invalid business input that is not a bean-validation error. */
public class BadRequestException extends AppException {

    public BadRequestException(String message) {
        super(message);
    }
}
