package com.anwar.digibankapi.model;

import java.time.LocalDateTime;

public record TransactionInfo(
        int id,
        String transactionDetails,
        LocalDateTime timestamp
) {}
