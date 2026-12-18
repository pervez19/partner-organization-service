package com.mycompany.partnerorganizationservice.filter;

import com.mycompany.partnerorganizationservice.enums.AuditAction;
import com.mycompany.partnerorganizationservice.enums.AuditEntityType;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** GET /api/v1/audit-logs?search=&entityType=&action=&entityId=&performedById= (+ paging). Empty field = no filter. */
@Data
@EqualsAndHashCode(callSuper = true)
public class AuditLogFilter extends Pagination {
    private String search;
    private Long performedById;
    private AuditEntityType entityType;
    private AuditAction action;
    private Long entityId;
}
