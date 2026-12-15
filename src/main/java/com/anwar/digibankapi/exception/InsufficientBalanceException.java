package com.anwar.digibankapi.exception;

// Custom Domain Exception for transfers exceeding balance_amount

public class InsufficientBalanceException extends RuntimeException{

    public InsufficientBalanceException(String message)
    {
        super(message);
    }
}
