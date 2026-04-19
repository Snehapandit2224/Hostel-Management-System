package com.hms.exception;

/** Thrown when a resource already exists or a constraint would be violated. */
public class ConflictException extends RuntimeException {
    public ConflictException(String msg) { super(msg); }
}
