package com.anwar.digibankapi.dto;

import jakarta.validation.constraints.NotBlank;

public record ClientOtpVerifyRequest(
        @NotBlank(message = "Account number is required")
        String accountNumber,

        @NotBlank(message = "OTP is required")
        String otp
) {}
