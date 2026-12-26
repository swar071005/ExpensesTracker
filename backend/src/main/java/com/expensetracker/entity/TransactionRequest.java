package com.expensetracker.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionRequest(

        @NotBlank(message = "Title is required")
        String title,

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
        BigDecimal amount,

        @NotBlank(message = "Type is required")
        String type,

        @NotBlank(message = "Category is required")
        String category,

        @NotNull(message = "Transaction date is required")
        LocalDate transactionDate,

        String description

) {}