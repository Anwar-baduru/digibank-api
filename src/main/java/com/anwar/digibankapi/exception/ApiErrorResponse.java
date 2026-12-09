package com.anwar.digibankapi.exception;

import java.time.LocalDateTime;
import java.util.Map;

// to return a structured JSON error response message

public record ApiErrorResponse(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        Map<String,String> validationErrors
) {
    public ApiErrorResponse(int status,String error,String message)
    {
        this(LocalDateTime.now(),status,error,message,null);
    }
}
