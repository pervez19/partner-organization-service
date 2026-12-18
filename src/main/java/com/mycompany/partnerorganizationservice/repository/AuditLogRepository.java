package com.mycompany.partnerorganizationservice.repository;

import com.mycompany.partnerorganizationservice.entity.AuditLogEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

// Only AuditLogServiceImpl uses this. Audit logs are inserted and listed, never changed or deleted.
public interface AuditLogRepository extends JpaRepository<AuditLogEntity, Long>, JpaSpecificationExecutor<AuditLogEntity> {
}
