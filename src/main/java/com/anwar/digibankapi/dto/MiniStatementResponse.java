package com.anwar.digibankapi.dto;

import com.anwar.digibankapi.model.TransactionInfo;

import java.math.BigDecimal;
import java.util.List;

public record MiniStatementResponse(
        String accountNumber,
        String clientName,
        BigDecimal currentBalance,
        List<TransactionInfo> recentTransactions
) {}
