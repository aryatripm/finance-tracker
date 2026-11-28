package com.financetracker.features.asset.repository;

import com.financetracker.features.asset.model.Asset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AssetRepository extends JpaRepository<Asset, Integer>, JpaSpecificationExecutor<Asset> {

    List<Asset> findAllByUser_Id(UUID userId);

    Optional<Asset> findByIdAndUser_Id(Integer id, UUID userId);
}
