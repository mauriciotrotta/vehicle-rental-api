package com.ironhack.vehiclerental.exception;

/** The request breaks a business rule, e.g. an end date before the start date. */
public class BadRequestException extends RuntimeException {

    public BadRequestException(String message) {
        super(message);
    }
}
