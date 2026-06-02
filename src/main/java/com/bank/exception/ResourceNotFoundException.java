package com.bank.exception;

/**
 * ResourceNotFoundException — HTTP 404 trigger.
 * Thrown by services when a requested Customer or Account ID does not exist.
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }

    /** Convenience constructor: "Customer with id 5 not found." */
    public ResourceNotFoundException(String resource, Object id) {
        super(resource + " with id " + id + " not found.");
    }
}
