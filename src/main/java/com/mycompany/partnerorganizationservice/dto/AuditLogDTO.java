package com.mycompany.partnerorganizationservice.dto;

import com.mycompany.partnerorganizationservice.enums.AuditAction;
import com.mycompany.partnerorganizationservice.enums.AuditEntityType;

/** One audit log entry. oldValues / newValues are JSON text (null for "no value", e.g. oldValues of a CREATE). */
public record AuditLogDTO(
        Long id,
        AuditEntityType entityType,
        Long entityId,
        AuditAction action,
        String oldValues,
        String newValues,
        Long performedById,
        String performedBy,
        Long performedAt
) {
}
