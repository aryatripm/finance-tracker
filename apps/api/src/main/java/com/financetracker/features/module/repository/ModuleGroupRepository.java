package com.financetracker.features.module.repository;

import com.financetracker.features.module.model.ModuleGroup;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ModuleGroupRepository extends JpaRepository<ModuleGroup, Integer>, JpaSpecificationExecutor<ModuleGroup> {
    Optional<ModuleGroup> findByName(String name);
}
