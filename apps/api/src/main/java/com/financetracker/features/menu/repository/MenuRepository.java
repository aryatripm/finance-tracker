package com.financetracker.features.menu.repository;

import com.financetracker.features.menu.model.Menu;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;
import java.util.Optional;

public interface MenuRepository extends JpaRepository<Menu, Integer>, JpaSpecificationExecutor<Menu> {

    Optional<List<Menu>> findByParentId(Integer parentId);

    Optional<List<Menu>> findByParentIsNull();
}
