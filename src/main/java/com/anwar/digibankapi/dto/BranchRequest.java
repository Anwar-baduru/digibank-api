package com.anwar.digibankapi.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record BranchRequest (
        @NotBlank(message = "City is required")
        String city,

        @NotBlank(message = "Region is required")
        String region,

        @NotBlank(message = "Branch code is required")
        @Pattern(regexp = "^[0-9]{4}$", message = "Branch code must be a 4-digit number")
        String branchCode
){}
