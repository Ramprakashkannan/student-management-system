package com.cse.sms.exception;

/** Thrown when authentication fails or credentials are missing. Maps to HTTP 401. */
public class UnauthorizedException extends AppException {

    public UnauthorizedException(String message) {
        super(message);
    }
}
