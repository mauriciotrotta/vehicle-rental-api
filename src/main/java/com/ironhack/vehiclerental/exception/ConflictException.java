package com.ironhack.vehiclerental.exception;

/** The request is valid but clashes with the current state, e.g. a duplicate plate. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
