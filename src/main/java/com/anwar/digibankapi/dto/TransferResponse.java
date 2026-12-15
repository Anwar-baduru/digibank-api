package com.anwar.digibankapi.dto;

import java.math.BigDecimal;

public record TransferResponse(
        String message,
        String senderAccountNumber,
        String receiverAccountNumber,
        String receiverName,
        BigDecimal transferredAmount,
        BigDecimal updatedSenderBalance
) {}
