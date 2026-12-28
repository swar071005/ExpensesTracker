package com.expensetracker.controller;

import com.expensetracker.dto.*;
import com.expensetracker.service.WalletService;

import jakarta.validation.Valid;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/wallet")
public class WalletController {

    private final WalletService walletService;

    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    // Get wallet balance
    @GetMapping
    public WalletResponse getWallet(Authentication authentication) {
        return walletService.getWallet(authentication.getName());
    }

    // Get cashback history
    @GetMapping("/history")
    public List<CashbackHistoryResponse> getHistory(
            Authentication authentication) {

        return walletService.getHistory(authentication.getName());
    }

    // Get active cashback rules
    @GetMapping("/rules")
    public List<CashbackRuleResponse> getRules() {
        return walletService.getRules();
    }

    // Redeem cashback
    @PostMapping("/redeem")
    public WalletResponse redeemCashback(
            @Valid @RequestBody RedeemRequest request,
            Authentication authentication) {

        return walletService.redeemCashback(
                request.amount(),
                authentication.getName()
        );
    }
}
