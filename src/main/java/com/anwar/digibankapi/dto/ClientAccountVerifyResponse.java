package com.anwar.digibankapi.dto;

public record ClientAccountVerifyResponse(
        String accountNumber,
        String clientName,
        String maskedPhoneNumber,
        String message
) {}
