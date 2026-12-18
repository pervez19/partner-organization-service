package com.mycompany.partnerorganizationservice.repository;

import com.mycompany.partnerorganizationservice.entity.AuditLogEntity;
import com.mycompany.partnerorganizationservice.filter.AuditLogFilter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;

public interface AuditLogRepositoryCustom {

    Page<AuditLogEntity> search(String accountId, AuditLogFilter filter, Pageable pageable);

    List<AuditLogEntity> search(String accountId, AuditLogFilter filter, Sort sort);
}
