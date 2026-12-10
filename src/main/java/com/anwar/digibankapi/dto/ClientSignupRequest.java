package com.anwar.digibankapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record ClientSignupRequest(
        @NotBlank(message = "Account number is required")
        String accountNumber,

        @NotBlank(message = "Phone number is required")
        @Pattern(regexp = "^[0-9]{10}$", message = "Phone number must be 10 digits")
        String phoneNumber,

        @NotBlank(message = "OTP is required")
        String otp,

        @NotBlank(message = "Password is required")
        @Size(min = 8, message = "Password must be >= 8 characters")
        String password,

        @NotBlank(message = "Transaction PIN is required")
        @Pattern(regexp = "^[0-9]{6}$", message = "PIN must be exactly 6 digits")
        String pin
) { }
