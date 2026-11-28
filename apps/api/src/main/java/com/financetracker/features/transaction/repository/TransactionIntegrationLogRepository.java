package com.financetracker.features.transaction.repository;

import com.financetracker.features.transaction.model.TransactionIntegrationLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface TransactionIntegrationLogRepository extends JpaRepository<TransactionIntegrationLog, Integer>, JpaSpecificationExecutor<TransactionIntegrationLog> {
}
