package com.mycompany.partnerorganizationservice.exception;

/** 400 - a business rule was broken (e.g. end date before start date). */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) {
        super(message);
    }
}
