package com.financetracker.features.transaction.repository;

import com.financetracker.features.transaction.model.TransactionIntegration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface TransactionIntegrationRepository extends JpaRepository<TransactionIntegration, Integer>, JpaSpecificationExecutor<TransactionIntegration> {

    TransactionIntegration findByIntegrationNameAndUser_Id(String integrationName, UUID id);
}
