package com.anwar.digibankapi.exception;

// Custom Domain Exception for missing account number, missing branch, or no accounts found for a given type

public class ResourceNotFoundException extends RuntimeException{

    public ResourceNotFoundException(String message)
    {
        super(message);
    }
}
