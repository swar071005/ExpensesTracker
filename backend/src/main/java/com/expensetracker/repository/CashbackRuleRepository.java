package com.expensetracker.repository;

import com.expensetracker.entity.CashbackRule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CashbackRuleRepository
        extends JpaRepository<CashbackRule, Long> {

    Optional<CashbackRule> findByCategoryIgnoreCaseAndIsActiveTrue(
            String category
    );
}
