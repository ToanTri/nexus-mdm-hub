package com.nexusmdm.hub.repository;

import com.nexusmdm.hub.domain.GoldenAsset;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GoldenAssetRepository extends JpaRepository<GoldenAsset, UUID> {

    Optional<GoldenAsset> findByAssetCode(String assetCode);

    // Dùng JOIN FETCH để tránh lỗi kinh điển N+1 Query trong Hibernate
    @Query("SELECT DISTINCT a FROM GoldenAsset a LEFT JOIN FETCH a.sourceXrefs WHERE a.facilityCode = :code")
    List<GoldenAsset> findByFacilityCodeWithXrefs(@Param("code") String facilityCode);

    @Query("SELECT DISTINCT a FROM GoldenAsset a LEFT JOIN FETCH a.sourceXrefs")
    List<GoldenAsset> findAllWithXrefs();
}
