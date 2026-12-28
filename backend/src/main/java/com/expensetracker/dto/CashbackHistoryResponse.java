package com.expensetracker.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record CashbackHistoryResponse(
        Long id,
        String entryType,
        BigDecimal amount,
        String description,
        LocalDateTime createdAt,
        Long transactionId
) {}
