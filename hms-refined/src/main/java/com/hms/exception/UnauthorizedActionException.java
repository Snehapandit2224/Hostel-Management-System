package com.hms.exception;

/** Thrown when a user tries to perform an action beyond their role/ownership. */
public class UnauthorizedActionException extends RuntimeException {
    public UnauthorizedActionException(String msg) { super(msg); }
}
