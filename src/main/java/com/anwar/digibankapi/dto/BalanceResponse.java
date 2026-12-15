package com.anwar.digibankapi.dto;

import java.math.BigDecimal;

public record BalanceResponse(
        String accountType,
        BigDecimal balanceAmount,
        String message
) {}
