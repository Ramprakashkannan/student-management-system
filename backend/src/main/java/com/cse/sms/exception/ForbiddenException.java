package com.cse.sms.exception;

/** Thrown when an authenticated user is not allowed to access a resource. */
public class ForbiddenException extends AppException {

    public ForbiddenException(String message) {
        super(message);
    }
}
