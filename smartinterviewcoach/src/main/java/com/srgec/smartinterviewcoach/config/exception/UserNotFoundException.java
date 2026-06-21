package com.srgec.smartinterviewcoach.config.exception;

public class UserNotFoundException extends RuntimeException {
    public UserNotFoundException() {
        super("User not found!");
    }
    
    public UserNotFoundException(String message) {
        super(message);
    }
}