package com.expensetracker.repository;

import com.expensetracker.entity.RewardWallet;
import com.expensetracker.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import java.util.Optional;

public interface RewardWalletRepository
        extends JpaRepository<RewardWallet, Long> {

    Optional<RewardWallet> findByUser(User user);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT w FROM RewardWallet w WHERE w.user = :user")
    Optional<RewardWallet> findByUserForUpdate(@Param("user") User user);
}
