package com.expensetracker.service;

import com.expensetracker.dto.*;
import com.expensetracker.entity.*;
import com.expensetracker.repository.*;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

@Service
public class WalletService {

    private static final BigDecimal MINIMUM_REDEMPTION =
            new BigDecimal("100.00");

    private final RewardWalletRepository walletRepository;
    private final CashbackRuleRepository ruleRepository;
    private final CashbackHistoryRepository historyRepository;
    private final UserRepository userRepository;

    public WalletService(
            RewardWalletRepository walletRepository,
            CashbackRuleRepository ruleRepository,
            CashbackHistoryRepository historyRepository,
            UserRepository userRepository) {

        this.walletRepository = walletRepository;
        this.ruleRepository = ruleRepository;
        this.historyRepository = historyRepository;
        this.userRepository = userRepository;
    }

    // Get wallet balance and totals
    @Transactional(readOnly = true)
    public WalletResponse getWallet(String email) {

        User user = getUser(email);

        return walletRepository.findByUser(user)
                .map(wallet -> new WalletResponse(
                        wallet.getBalance(),
                        wallet.getTotalEarned(),
                        wallet.getTotalRedeemed()
                ))
                .orElse(new WalletResponse(
                        BigDecimal.ZERO,
                        BigDecimal.ZERO,
                        BigDecimal.ZERO
                ));
    }

    // Get cashback history
    @Transactional(readOnly = true)
    public List<CashbackHistoryResponse> getHistory(String email) {

        User user = getUser(email);

        return historyRepository
                .findByUserOrderByCreatedAtDesc(user)
                .stream()
                .map(record -> new CashbackHistoryResponse(
                        record.getId(),
                        record.getEntryType().name(),
                        record.getAmount(),
                        record.getDescription(),
                        record.getCreatedAt(),
                        record.getTransaction() != null
                                ? record.getTransaction().getId()
                                : null
                ))
                .toList();
    }

    // Get active cashback rules
    @Transactional(readOnly = true)
    public List<CashbackRuleResponse> getRules() {

        return ruleRepository.findAll()
                .stream()
                .filter(rule -> Boolean.TRUE.equals(rule.getIsActive()))
                .map(rule -> new CashbackRuleResponse(
                        rule.getCategory(),
                        rule.getCashbackPercentage()
                ))
                .toList();
    }

    // Redeem cashback
    @Transactional
    public WalletResponse redeemCashback(
            BigDecimal amount, String email) {

        if (amount == null ||
                amount.compareTo(MINIMUM_REDEMPTION) < 0) {
            throw new IllegalArgumentException(
                    "Minimum redemption amount is 100");
        }

        if (amount.scale() > 2) {
            throw new IllegalArgumentException(
                    "Amount can have at most 2 decimal places");
        }

        User user = getUser(email);

        // Lock user first to synchronize wallet operations
        User lockedUser = userRepository
                .findByIdForUpdate(user.getId())
                .orElseThrow(() ->
                        new RuntimeException("User not found"));

        // Lock the wallet before checking its balance
        RewardWallet wallet = walletRepository
                .findByUserForUpdate(lockedUser)
                .orElseThrow(() ->
                        new IllegalStateException(
                                "No reward wallet exists. Earn cashback first."));

        if (wallet.getBalance().compareTo(amount) < 0) {
            throw new IllegalArgumentException(
                    "Insufficient cashback balance. Available balance: "
                    + wallet.getBalance());
        }

        wallet.setBalance(wallet.getBalance().subtract(amount));

        wallet.setTotalRedeemed(
                wallet.getTotalRedeemed().add(amount));

        walletRepository.save(wallet);

        // Record redemption in history
        CashbackHistory history = new CashbackHistory();

        history.setUser(lockedUser);
        history.setTransaction(null);
        history.setEntryType(CashbackHistory.EntryType.REDEEM);
        history.setAmount(amount);
        history.setDescription("Cashback redeemed");

        historyRepository.save(history);

        return new WalletResponse(
                wallet.getBalance(),
                wallet.getTotalEarned(),
                wallet.getTotalRedeemed()
        );
    }

    // Find user using authenticated email
    private User getUser(String email) {

        return userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new RuntimeException("User not found"));
    }
}
