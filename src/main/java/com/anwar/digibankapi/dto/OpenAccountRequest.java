package com.anwar.digibankapi.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

import java.math.BigDecimal;

public record OpenAccountRequest(
        @NotBlank(message = "Client name is required")
        String clientName,

        @NotBlank(message = "Phone number is required")
        @Pattern(regexp = "^[0-9]{10}$", message = "Phone number must be 10 digits")
        String phoneNumber,

        @NotBlank(message = "Address is required")
        String address,

        @NotBlank(message = "City is required")
        String city,

        @NotBlank(message = "Region is required")
        String region,

        @NotBlank(message = "Account type is required")
        @Pattern(regexp = "(?i)^(savings|current|business)$", message = "Account type must be savings, current, or business")
        String accountType,

        @NotNull(message = "Initial deposit is required")
        @DecimalMin(value = "0.00", message = "Initial deposit cannot be negative")
        BigDecimal initialDeposit,

        @NotBlank(message = "Employee ID (createdBy) is required")
        String createdBy
) {}
