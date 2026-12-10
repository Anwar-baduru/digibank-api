package com.anwar.digibankapi.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
        @NotBlank(message = "User ID (Employee ID or Account Number) is required")
        String userId,

        @NotBlank(message = "Password is required")
        String password
) {}
