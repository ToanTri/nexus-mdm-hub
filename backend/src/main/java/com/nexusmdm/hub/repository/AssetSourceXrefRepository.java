package com.nexusmdm.hub.repository;

import com.nexusmdm.hub.domain.AssetSourceXref;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface AssetSourceXrefRepository extends JpaRepository<AssetSourceXref, UUID> {

    Optional<AssetSourceXref> findBySourceSystemAndSourceRecordId(String sourceSystem, String sourceRecordId);
}
