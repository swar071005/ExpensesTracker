package com.expensetracker.dto;

import java.math.BigDecimal;

public record WalletResponse(
        BigDecimal balance,
        BigDecimal totalEarned,
        BigDecimal totalRedeemed
) {}
