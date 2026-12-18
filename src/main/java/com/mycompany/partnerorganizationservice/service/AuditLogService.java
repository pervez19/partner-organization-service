package com.mycompany.partnerorganizationservice.service;

import com.mycompany.partnerorganizationservice.dto.AuditLogDTO;
import com.mycompany.partnerorganizationservice.dto.ListFilters.AuditLogFilter;
import com.mycompany.partnerorganizationservice.dto.PageQuery;
import com.mycompany.partnerorganizationservice.dto.PageResponse;
import com.mycompany.partnerorganizationservice.enums.AuditAction;
import com.mycompany.partnerorganizationservice.enums.AuditEntityType;
import com.mycompany.partnerorganizationservice.security.CurrentUser;

public interface AuditLogService {

    /**
     * Saves one audit entry in the caller's transaction: if the change is rolled back, so is its audit entry.
     *
     * @param before the record before the change (null for CREATE / ASSIGN)
     * @param after  the record after the change (null for DELETE)
     */
    void record(CurrentUser user, AuditEntityType entityType, Long entityId, AuditAction action, Object before, Object after);

    PageResponse<AuditLogDTO> findAll(String accountId, AuditLogFilter filter, PageQuery pageQuery);
}
