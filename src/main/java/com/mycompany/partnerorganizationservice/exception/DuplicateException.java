package com.mycompany.partnerorganizationservice.exception;

/** 400 - a code that must be unique is already used. */
public class DuplicateException extends RuntimeException {
    public DuplicateException(String message) {
        super(message);
    }
}
