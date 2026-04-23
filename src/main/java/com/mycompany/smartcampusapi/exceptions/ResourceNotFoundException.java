package com.mycompany.smartcampusapi.exceptions;

// Simple custom exception for resources not found
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
