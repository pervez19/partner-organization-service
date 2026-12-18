package com.mycompany.partnerorganizationservice.entity;

import com.mycompany.partnerorganizationservice.enums.OrganizationType;
import com.mycompany.partnerorganizationservice.enums.PartnerStatus;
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

@Getter
@Setter
@Entity
@Table(name = "partners")
public class PartnerEntity extends SoftDeleteModel {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "partners_seq")
    @SequenceGenerator(name = "partners_seq", sequenceName = "partners_seq", allocationSize = 50)
    private Long id;

    @Column(name = "account_id", nullable = false, updatable = false)
    private String accountId;

    @Column(name = "organization_name", nullable = false)
    private String organizationName;

    @Column(name = "organization_code", nullable = false)
    private String organizationCode;

    @Enumerated(EnumType.STRING)
    @Column(name = "organization_type", nullable = false)
    private OrganizationType organizationType;

    private String description;

    @Column(name = "contact_person")
    private String contactPerson;

    private String email;

    private String phone;

    private String address;

    private String country;

    private String website;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PartnerStatus status;
}
