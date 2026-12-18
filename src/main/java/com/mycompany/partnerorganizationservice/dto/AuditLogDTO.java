package com.mycompany.partnerorganizationservice.dto;

import com.mycompany.partnerorganizationservice.enums.AuditAction;
import com.mycompany.partnerorganizationservice.enums.AuditEntityType;
import lombok.Data;
import lombok.experimental.Accessors;

/** One audit log entry. oldValues / newValues are JSON text (null for "no value", e.g. oldValues of a CREATE). */
@Data
@Accessors(chain = true)
public class AuditLogDTO {
    private Long id;
    private AuditEntityType entityType;
    private Long entityId;
    private AuditAction action;
    private String oldValues;
    private String newValues;
    private Long performedById;
    private String performedBy;
    private Long performedAt;
}
