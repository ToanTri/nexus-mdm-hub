package com.nexusmdm.hub.repository;

import com.nexusmdm.hub.domain.DataQualityAudit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface DataQualityAuditRepository extends JpaRepository<DataQualityAudit, UUID> {

    List<DataQualityAudit> findByStatusOrderByCreatedAtDesc(String status);
}
