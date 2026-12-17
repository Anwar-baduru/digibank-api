package com.anwar.digibankapi.dto;

public record ClientOtpVerifyResponse(
        String accountNumber,
        String otp,
        String message
) {}
