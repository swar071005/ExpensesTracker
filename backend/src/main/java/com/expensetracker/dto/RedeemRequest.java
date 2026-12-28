package com.expensetracker.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record RedeemRequest(
        @NotNull(message = "Redemption amount is required")
        @DecimalMin(value = "100.00", message = "Minimum redemption amount is 100")
        @Digits(integer = 10, fraction = 2, message = "Amount can have at most 2 decimal places")
        BigDecimal amount
) {}
