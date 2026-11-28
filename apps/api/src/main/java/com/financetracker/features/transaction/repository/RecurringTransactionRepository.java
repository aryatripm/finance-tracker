package com.financetracker.features.transaction.repository;

import com.financetracker.features.transaction.model.RecurringTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface RecurringTransactionRepository extends JpaRepository<RecurringTransaction, Integer>, JpaSpecificationExecutor<RecurringTransaction> {
    List<RecurringTransaction> findAllByUser_Id(java.util.UUID userId);
}
