package com.mycompany.partnerorganizationservice.exception;

/** 404 - the record does not exist, or belongs to another account. */
public class DataNotFoundException extends RuntimeException {
    public DataNotFoundException(String message) {
        super(message);
    }
}
