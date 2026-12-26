
package com.expensetracker.service;

import com.expensetracker.dto.DashboardResponse;
import com.expensetracker.dto.TransactionRequest;
import com.expensetracker.dto.TransactionResponse;
import com.expensetracker.entity.Transaction;
import com.expensetracker.entity.User;
import com.expensetracker.repository.TransactionRepository;
import com.expensetracker.repository.UserRepository;
import com.expensetracker.dto.DashboardResponse;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;

    public TransactionService(
            TransactionRepository transactionRepository,
            UserRepository userRepository) {
        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
    }

    // Add transaction
    public TransactionResponse addTransaction(
            TransactionRequest request, String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        Transaction transaction = new Transaction();

        transaction.setTitle(request.title());
        transaction.setAmount(request.amount());

        // Validate transaction type
        String type = request.type().toUpperCase();

        if (!type.equals("INCOME") && !type.equals("EXPENSE")) {
            throw new IllegalArgumentException(
                    "Transaction type must be INCOME or EXPENSE");
        }

        transaction.setType(type);
        transaction.setCategory(request.category());
        transaction.setTransactionDate(request.transactionDate());
        transaction.setDescription(request.description());
        transaction.setUser(user);

        Transaction saved = transactionRepository.save(transaction);

        return mapToResponse(saved);
    }

    // Get all transactions of logged-in user
    public List<TransactionResponse> getTransactions(String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        return transactionRepository.findByUser(user)
                .stream()
                .map(this::mapToResponse)
                .toList();
    }

    // Convert Entity to Response DTO
    private TransactionResponse mapToResponse(Transaction transaction) {

        return new TransactionResponse(
                transaction.getId(),
                transaction.getTitle(),
                transaction.getAmount(),
                transaction.getType(),
                transaction.getCategory(),
                transaction.getTransactionDate(),
                transaction.getDescription()
        );
    }

// Update transaction belonging to logged-in user
public TransactionResponse updateTransaction(
        Long id, TransactionRequest request, String email) {

    User user = userRepository.findByEmail(email)
            .orElseThrow(() ->
                    new RuntimeException("User not found"));

    Transaction transaction = transactionRepository
            .findByIdAndUser(id, user)
            .orElseThrow(() ->
                    new RuntimeException("Transaction not found"));

    String type = request.type().toUpperCase();

    if (!type.equals("INCOME") && !type.equals("EXPENSE")) {
        throw new IllegalArgumentException(
                "Transaction type must be INCOME or EXPENSE");
    }

    transaction.setTitle(request.title());
    transaction.setAmount(request.amount());
    transaction.setType(type);
    transaction.setCategory(request.category());
    transaction.setTransactionDate(request.transactionDate());
    transaction.setDescription(request.description());

    Transaction updated = transactionRepository.save(transaction);

    return mapToResponse(updated);
}

    // Delete transaction belonging to logged-in user
public void deleteTransaction(Long id, String email) {

    User user = userRepository.findByEmail(email)
            .orElseThrow(() ->
                    new RuntimeException("User not found"));

    Transaction transaction = transactionRepository
            .findByIdAndUser(id, user)
            .orElseThrow(() ->
                    new RuntimeException("Transaction not found"));

    transactionRepository.delete(transaction);
}

// Get dashboard summary
public DashboardResponse getDashboardSummary(String email) {

    User user = userRepository.findByEmail(email)
            .orElseThrow(() ->
                    new RuntimeException("User not found"));

    BigDecimal totalIncome =
            transactionRepository.sumAmountByUserAndType(user, "INCOME");

    BigDecimal totalExpenses =
            transactionRepository.sumAmountByUserAndType(user, "EXPENSE");

    BigDecimal balance = totalIncome.subtract(totalExpenses);

    return new DashboardResponse(
            totalIncome,
            totalExpenses,
            balance
    );
}
}
