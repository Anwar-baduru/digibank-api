package com.anwar.digibankapi.dto;

import java.math.BigDecimal;

public record DepositResponse(
        String accountNumber,
        BigDecimal updatedBalance,
        String message
) {}
