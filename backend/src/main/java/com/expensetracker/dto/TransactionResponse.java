package com.expensetracker.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionResponse(
        Long id,
        String title,
        BigDecimal amount,
        String type,
        String category,
        LocalDate transactionDate,
        String description
) {}