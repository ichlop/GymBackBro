package com.example.exception;

/**
 * Thrown when a requested domain resource (room, reservation, user, etc.)
 * cannot be found. Mapped to an HTTP 404 response by {@link com.example.exception.GlobalExceptionHandler}.
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
