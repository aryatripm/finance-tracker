package com.financetracker.features.module.repository;

import com.financetracker.features.module.model.Module;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

@Repository
public interface ModuleRepository extends JpaRepository<com.financetracker.features.module.model.Module, Integer>, JpaSpecificationExecutor<Module> {
}

