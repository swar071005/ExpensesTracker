
package com.expensetracker.repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.expensetracker.entity.Transaction;
import com.expensetracker.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository
        extends JpaRepository<Transaction, Long> {

    // Get all transactions belonging to a user
    List<Transaction> findByUser(User user);

    // Find transaction by ID and user
    Optional<Transaction> findByIdAndUser(Long id, User user);

    // Calculate total income
   @Query("SELECT COALESCE(SUM(t.amount), 0) FROM Transaction t WHERE t.user = :user AND t.type = :type")
BigDecimal sumAmountByUserAndType(
        @Param("user") User user,
        @Param("type") String type);
}
