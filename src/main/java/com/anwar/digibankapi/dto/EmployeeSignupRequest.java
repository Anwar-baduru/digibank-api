package com.anwar.digibankapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record EmployeeSignupRequest(
        @NotBlank(message = "Employee name is required")
        String name,

        @NotBlank(message = "Phone number is required")
        @Pattern(regexp = "^[0-9]{10}$", message = "Phone number must be 10 digits")
        String phoneNumber,

        @NotBlank(message = "Address is required")
        String address,

        @NotBlank(message = "Password is required")
        @Size(min = 8, message = "Password must be >= 8 characters")
        String password,

        @NotBlank(message = "Manager security key is required")
        String securityKey
) {}
