package com.mycompany.partnerorganizationservice.dto;

import com.mycompany.partnerorganizationservice.enums.OrganizationType;
import com.mycompany.partnerorganizationservice.enums.PartnerStatus;
import lombok.Data;
import lombok.experimental.Accessors;

/** A partner as sent to the client. */
@Data
@Accessors(chain = true)
public class PartnerDTO {
    private Long id;
    private String organizationName;
    private String organizationCode;
    private OrganizationType organizationType;
    private String description;
    private String contactPerson;
    private String email;
    private String phone;
    private String address;
    private String country;
    private String website;
    private PartnerStatus status;
    private Long version;
    private String createdBy;
    private Long createdAt;
    private String updatedBy;
    private Long updatedAt;
}
