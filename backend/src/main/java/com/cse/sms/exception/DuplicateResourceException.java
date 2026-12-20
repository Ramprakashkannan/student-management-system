package com.cse.sms.exception;

/** Thrown when a unique constraint or business uniqueness rule would be violated. */
public class DuplicateResourceException extends AppException {

    public DuplicateResourceException(String message) {
        super(message);
    }
}
