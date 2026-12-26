package com.expensetracker.controller;

import com.expensetracker.dto.TransactionRequest;
import com.expensetracker.dto.TransactionResponse;
import com.expensetracker.service.TransactionService;

import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.expensetracker.dto.DashboardResponse;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService transactionService;

    public TransactionController(TransactionService transactionService) {
        this.transactionService = transactionService;
    }

    // Add transaction
    @PostMapping
    public TransactionResponse addTransaction(
            @Valid @RequestBody TransactionRequest request,
            Authentication authentication) {

        return transactionService.addTransaction(
                request, authentication.getName());
    }

    // Get all transactions
    @GetMapping
    public List<TransactionResponse> getTransactions(
            Authentication authentication) {

        return transactionService.getTransactions(
                authentication.getName());
    }

    // Delete transaction
@DeleteMapping("/{id}")
public String deleteTransaction(
        @PathVariable Long id,
        Authentication authentication) {

    transactionService.deleteTransaction(
            id, authentication.getName());

    return "Transaction deleted successfully";
}

// Update transaction
@PutMapping("/{id}")
public TransactionResponse updateTransaction(
        @PathVariable Long id,
        @Valid @RequestBody TransactionRequest request,
        Authentication authentication) {

    return transactionService.updateTransaction(
            id, request, authentication.getName());
}
// Get dashboard summary
@GetMapping("/summary")
public DashboardResponse getDashboardSummary(
        Authentication authentication) {

    return transactionService.getDashboardSummary(
            authentication.getName());
}
}