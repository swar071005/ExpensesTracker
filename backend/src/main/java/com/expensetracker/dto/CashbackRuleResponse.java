package com.expensetracker.dto;

import java.math.BigDecimal;

public record CashbackRuleResponse(
        String category,
        BigDecimal cashbackPercentage
) {}
