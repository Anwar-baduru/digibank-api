package com.anwar.digibankapi.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

// helper class for clean RowMapper mapping
public record ClientAccount(
        String accountNumber,
        String clientName,
        String clientPhoneNumber,
        String clientAddress,
        String accountType,
        BigDecimal balanceAmount,
        String createdBy,
        LocalDateTime createdAt
) {}
