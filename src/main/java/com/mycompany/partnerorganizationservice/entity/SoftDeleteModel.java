package com.mycompany.partnerorganizationservice.entity;

import jakarta.persistence.Column;
import jakarta.persistence.MappedSuperclass;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.Setter;

/**
 * For records that are never really deleted (partners, projects): "delete" only marks them,
 * so history and audit logs keep pointing at a real row.
 */
@Getter
@Setter
@MappedSuperclass
public abstract class SoftDeleteModel extends AuditModel<String> {

    @Column(name = "is_deleted", nullable = false)
    private Boolean isDeleted = false;

    @Column(name = "deleted_by")
    private String deletedBy;

    @Column(name = "deleted_at")
    private Long deletedAt;

    /** Optimistic locking: an update based on an old copy of the row fails instead of overwriting newer data. */
    @Version
    @Column(name = "version", nullable = false)
    private Long version;

    public void markDeleted(String deletedByEmail) {
        this.isDeleted = true;
        this.deletedBy = deletedByEmail;
        this.deletedAt = System.currentTimeMillis();
    }
}
