package com.expensetracker.repository;

import com.expensetracker.entity.CashbackHistory;
import com.expensetracker.entity.User;
import com.expensetracker.entity.Transaction;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CashbackHistoryRepository
        extends JpaRepository<CashbackHistory, Long> {

    List<CashbackHistory> findByUserOrderByCreatedAtDesc(User user);

    List<CashbackHistory> findByTransactionOrderByCreatedAtAsc(
            Transaction transaction
    );

    List<CashbackHistory> findByTransactionAndEntryTypeOrderByCreatedAtAsc(
            Transaction transaction,
            CashbackHistory.EntryType entryType
    );
}
