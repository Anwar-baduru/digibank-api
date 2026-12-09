package com.anwar.digibankapi.exception;

//Custom Domain Exception for invalid manager securityKey, invalid OTP, wrong 6-digit PIN, self-transfer, or amount <= 0

public class InvalidOperationException extends RuntimeException{

    public InvalidOperationException(String message)
    {
        super(message);
    }
}
