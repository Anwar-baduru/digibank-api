package com.anwar.digibankapi.dto;

import jakarta.validation.constraints.NotBlank;

public record ClientAccountVerifyRequest(
        @NotBlank(message = "Account number is required")
        String accountNumber
) {}
