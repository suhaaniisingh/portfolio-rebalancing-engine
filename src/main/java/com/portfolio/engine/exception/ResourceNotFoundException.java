package com.portfolio.engine.exception;

/** Thrown when a client, product or holding doesn't exist. Mapped to HTTP 404. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
