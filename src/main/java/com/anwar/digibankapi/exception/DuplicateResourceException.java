package com.anwar.digibankapi.exception;

// Custom Domain Exception for duplicate (city, region), duplicate branchCode,
// duplicate employee phone, or already-registered client credentials

public class DuplicateResourceException extends RuntimeException {

    public DuplicateResourceException(String message)
    {
        super(message);
    }
}
