package com.hms.exception;

/** Thrown for invalid input not covered by Bean Validation. */
public class BadRequestException extends RuntimeException {
    public BadRequestException(String msg) { super(msg); }
}
