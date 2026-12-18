package com.mycompany.partnerorganizationservice.entity;

import com.mycompany.partnerorganizationservice.enums.AssignmentStatus;
import com.mycompany.partnerorganizationservice.enums.RelationshipType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;

/** A partner taking part in a project. Removing it sets status REMOVED, so the history is kept. */
@Getter
@Setter
@Entity
@Table(name = "partner_projects")
public class PartnerProjectEntity extends AuditModel<String> {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "partner_projects_seq")
    @SequenceGenerator(name = "partner_projects_seq", sequenceName = "partner_projects_seq", allocationSize = 50)
    private Long id;

    @Column(name = "account_id", nullable = false, updatable = false)
    private String accountId;

    // LAZY: lists load partner and project together in one query (see PartnerProjectRepository), never one by one
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "partner_id", nullable = false, updatable = false)
    private PartnerEntity partner;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false, updatable = false)
    private ProjectEntity project;

    @Enumerated(EnumType.STRING)
    @Column(name = "relationship_type", nullable = false)
    private RelationshipType relationshipType;

    @Column(name = "assigned_date", nullable = false)
    private LocalDate assignedDate;

    private String remarks;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AssignmentStatus status;
}
