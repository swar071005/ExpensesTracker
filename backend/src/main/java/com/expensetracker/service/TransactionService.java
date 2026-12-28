package com.expensetracker.service;

import com.expensetracker.dto.DashboardResponse;
import com.expensetracker.dto.TransactionRequest;
import com.expensetracker.dto.TransactionResponse;
import com.expensetracker.entity.Transaction;
import com.expensetracker.entity.User;
import com.expensetracker.repository.TransactionRepository;
import com.expensetracker.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final UserRepository userRepository;
    private final CashbackService cashbackService;

    public TransactionService(
            TransactionRepository transactionRepository,
            UserRepository userRepository,
            CashbackService cashbackService) {

        this.transactionRepository = transactionRepository;
        this.userRepository = userRepository;
        this.cashbackService = cashbackService;
    }

    // Add transaction
    public TransactionResponse addTransaction(
            TransactionRequest request, String email) {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        String type = request.type().toUpperCase();

        validateType(type);

        Transaction transaction = new Transaction();

        transaction.setTitle(request.title());
        transaction.setAmount(request.amount());
        transaction.setType(type);
        transaction.setCategory(request.category());
        transaction.setTransactionDate(request.transactionDate());
        transaction.setDescription(request.description());
        transaction.setUser(user);

        Transaction saved = transactionRepository.save(transaction);

        // Credit cashback only for eligible expenses
        cashbackService.earnCashback(saved);

        return mapToResponse(saved);
    }

    // Get all transactions of logged-in user
    @Transactional(readOnly = true)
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

    // Validate transaction type
    private void validateType(String type) {

        if (!type.equals("INCOME") && !type.equals("EXPENSE")) {
            throw new IllegalArgumentException(
                    "Transaction type must be INCOME or EXPENSE");
        }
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

        validateType(type);

        // Check whether cashback-related fields have changed
        boolean cashbackBasisChanged =
                !transaction.getType().equalsIgnoreCase(type)
                || transaction.getAmount().compareTo(request.amount()) != 0
                || !Objects.equals(
                        transaction.getCategory(),
                        request.category());

        // Reverse old cashback before changing the transaction
        if (cashbackBasisChanged) {
            cashbackService.reverseCashback(transaction);
        }

        transaction.setTitle(request.title());
        transaction.setAmount(request.amount());
        transaction.setType(type);
        transaction.setCategory(request.category());
        transaction.setTransactionDate(request.transactionDate());
        transaction.setDescription(request.description());

        Transaction updated = transactionRepository.save(transaction);

        // Calculate cashback again using updated values
        if (cashbackBasisChanged) {
            cashbackService.earnCashback(updated);
        }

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

        // Reverse cashback before deleting
        cashbackService.reverseCashback(transaction);

        // Preserve cashback history without transaction references
        cashbackService.detachHistoryFromTransaction(transaction);

        transactionRepository.delete(transaction);
    }

    // Get dashboard summary
    @Transactional(readOnly = true)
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
