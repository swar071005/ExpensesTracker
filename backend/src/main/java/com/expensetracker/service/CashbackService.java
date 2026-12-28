package com.expensetracker.service;

import com.expensetracker.entity.*;
import com.expensetracker.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
public class CashbackService {

    private final RewardWalletRepository walletRepository;
    private final CashbackRuleRepository ruleRepository;
    private final CashbackHistoryRepository historyRepository;
    private final UserRepository userRepository;

    public CashbackService(
            RewardWalletRepository walletRepository,
            CashbackRuleRepository ruleRepository,
            CashbackHistoryRepository historyRepository,
            UserRepository userRepository) {

        this.walletRepository = walletRepository;
        this.ruleRepository = ruleRepository;
        this.historyRepository = historyRepository;
        this.userRepository = userRepository;
    }

    // Calculate and credit cashback for an expense
    @Transactional
    public void earnCashback(Transaction transaction) {

        if (!"EXPENSE".equalsIgnoreCase(transaction.getType())) {
            return;
        }

        CashbackRule rule = ruleRepository
                .findByCategoryIgnoreCaseAndIsActiveTrue(
                        transaction.getCategory())
                .orElse(null);

        if (rule == null) {
            return;
        }

        BigDecimal cashback = transaction.getAmount()
                .multiply(rule.getCashbackPercentage())
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);

        if (cashback.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }

        List<CashbackHistory> existingHistory =
                historyRepository.findByTransactionOrderByCreatedAtAsc(
                        transaction);

        BigDecimal previousNetCashback = calculateNetCashback(existingHistory);

        if (previousNetCashback.compareTo(BigDecimal.ZERO) > 0) {
            throw new IllegalStateException(
                    "Cashback has already been credited for this transaction");
        }

        RewardWallet wallet = getOrCreateWallet(transaction.getUser());

        wallet.setBalance(wallet.getBalance().add(cashback));

        wallet.setTotalEarned(
                wallet.getTotalEarned().add(cashback));

        walletRepository.save(wallet);

        CashbackHistory history = new CashbackHistory();

        history.setUser(transaction.getUser());
        history.setTransaction(transaction);
        history.setEntryType(CashbackHistory.EntryType.EARN);
        history.setAmount(cashback);
        history.setDescription(
                "Cashback earned for " + transaction.getCategory());

        historyRepository.save(history);
    }

    // Reverse cashback when an expense is modified or deleted
    @Transactional
    public void reverseCashback(Transaction transaction) {

        List<CashbackHistory> historyRecords =
                historyRepository.findByTransactionOrderByCreatedAtAsc(
                        transaction);

        BigDecimal netCashback = calculateNetCashback(historyRecords);

        if (netCashback.compareTo(BigDecimal.ZERO) <= 0) {
            return;
        }

        RewardWallet wallet = walletRepository
                .findByUserForUpdate(transaction.getUser())
                .orElseThrow(() -> new IllegalStateException(
                        "Reward wallet not found"));

        if (wallet.getBalance().compareTo(netCashback) < 0) {
            throw new IllegalStateException(
                    "Cannot modify or delete this expense because its cashback "
                    + "has already been redeemed. Available balance: "
                    + wallet.getBalance()
                    + ", required reversal: "
                    + netCashback);
        }

        wallet.setBalance(wallet.getBalance().subtract(netCashback));
walletRepository.save(wallet);

        CashbackHistory reversal = new CashbackHistory();

        reversal.setUser(transaction.getUser());
        reversal.setTransaction(transaction);
        reversal.setEntryType(CashbackHistory.EntryType.REVERSAL);
        reversal.setAmount(netCashback);
        reversal.setDescription(
                "Cashback reversed for transaction #" + transaction.getId());

        historyRepository.save(reversal);
    }

    // Remove transaction references before deleting an expense
    @Transactional
    public void detachHistoryFromTransaction(Transaction transaction) {

        List<CashbackHistory> records =
                historyRepository.findByTransactionOrderByCreatedAtAsc(
                        transaction);

        for (CashbackHistory record : records) {
            record.setTransaction(null);
        }

        historyRepository.saveAll(records);
    }

    // Calculate net cashback after accounting for reversals
    private BigDecimal calculateNetCashback(
            List<CashbackHistory> records) {

        BigDecimal earned = BigDecimal.ZERO;
        BigDecimal reversed = BigDecimal.ZERO;

        for (CashbackHistory record : records) {

            if (record.getEntryType() == CashbackHistory.EntryType.EARN) {
                earned = earned.add(record.getAmount());
            }

            if (record.getEntryType() == CashbackHistory.EntryType.REVERSAL) {
                reversed = reversed.add(record.getAmount());
            }
        }

        return earned.subtract(reversed);
    }

    // Find existing wallet or create a new one
    private RewardWallet getOrCreateWallet(User user) {

        User lockedUser = userRepository.findByIdForUpdate(user.getId())
                .orElseThrow(() -> new IllegalStateException("User not found"));

        return walletRepository.findByUserForUpdate(lockedUser)
                .orElseGet(() -> {

                    RewardWallet wallet = new RewardWallet();

                    wallet.setUser(lockedUser);
                    wallet.setBalance(BigDecimal.ZERO);
                    wallet.setTotalEarned(BigDecimal.ZERO);
                    wallet.setTotalRedeemed(BigDecimal.ZERO);

                    return walletRepository.saveAndFlush(wallet);
                });
    }
}


