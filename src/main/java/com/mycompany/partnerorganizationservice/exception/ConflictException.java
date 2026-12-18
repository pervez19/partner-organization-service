package com.mycompany.partnerorganizationservice.exception;

/** 409 - the record was changed by someone else since it was loaded. */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) {
        super(message);
    }
}
