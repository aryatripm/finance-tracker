package com.financetracker.features.transaction.repository;

import com.financetracker.features.transaction.model.TransactionCategory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Optional;
import java.util.UUID;

public interface TransactionCategoryRepository extends JpaRepository<TransactionCategory, Integer>, JpaSpecificationExecutor<TransactionCategory> {
    // get list of transaction categories by user ID
    Page<TransactionCategory> findAllByUserId(Pageable pageable, UUID userId);

    // get list of transaction categories only parents by user ID
    Page<TransactionCategory> findAllByUserIdAndParentIsNull(Pageable pageable, UUID userId);

    // find by name for a specific user (used by import)
    Optional<TransactionCategory> findByNameAndUser_Id(String name, UUID userId);
}
