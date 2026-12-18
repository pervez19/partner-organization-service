package com.mycompany.partnerorganizationservice.entity;

import com.mycompany.partnerorganizationservice.enums.AuditAction;
import com.mycompany.partnerorganizationservice.enums.AuditEntityType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

/** One change to a partner, project or assignment. Only ever inserted; every column is read-only after that. */
@Getter
@Setter
@Entity
@Table(name = "audit_logs")
public class AuditLogEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "audit_logs_seq")
    @SequenceGenerator(name = "audit_logs_seq", sequenceName = "audit_logs_seq", allocationSize = 50)
    private Long id;

    @Column(name = "account_id", nullable = false, updatable = false)
    private String accountId;

    @Enumerated(EnumType.STRING)
    @Column(name = "entity_type", nullable = false, updatable = false)
    private AuditEntityType entityType;

    @Column(name = "entity_id", nullable = false, updatable = false)
    private Long entityId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, updatable = false)
    private AuditAction action;

    @Column(name = "old_values", updatable = false)
    private String oldValues;

    @Column(name = "new_values", updatable = false)
    private String newValues;

    /** The user's id: stays correct even if the user later changes their email. */
    @Column(name = "performed_by_id", nullable = false, updatable = false)
    private Long performedById;

    /** The user's email at the time of the change, for display. */
    @Column(name = "performed_by", updatable = false)
    private String performedBy;

    @Column(name = "performed_at", nullable = false, updatable = false)
    private Long performedAt;
}
