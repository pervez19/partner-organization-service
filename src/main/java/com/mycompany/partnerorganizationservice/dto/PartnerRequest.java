package com.mycompany.partnerorganizationservice.dto;

import com.mycompany.partnerorganizationservice.enums.OrganizationType;
import com.mycompany.partnerorganizationservice.enums.PartnerStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** Body of POST and PUT /api/v1/partners. */
@Data
public class PartnerRequest {

    /** The signed-in user's account. @PreAuthorize rejects (403) any other value. */
    @NotBlank(message = "Account id is required")
    private String accountId;

    @NotBlank(message = "Organization name is required")
    @Size(max = 150, message = "Organization name must be at most 150 characters")
    private String organizationName;

    @NotBlank(message = "Organization code is required")
    @Size(max = 50, message = "Organization code must be at most 50 characters")
    @Pattern(regexp = "^[A-Za-z0-9_-]+$", message = "Organization code may only contain letters, digits, - and _")
    private String organizationCode;

    @NotNull(message = "Organization type is required")
    private OrganizationType organizationType;

    @NotNull(message = "Status is required")
    private PartnerStatus status;

    @Size(max = 1000, message = "Description must be at most 1000 characters")
    private String description;

    @Size(max = 100, message = "Contact person must be at most 100 characters")
    private String contactPerson;

    @Email(message = "Email is not valid")
    @Size(max = 150, message = "Email must be at most 150 characters")
    private String email;

    @Size(max = 30, message = "Phone must be at most 30 characters")
    private String phone;

    @Size(max = 500, message = "Address must be at most 500 characters")
    private String address;

    @Size(max = 100, message = "Country must be at most 100 characters")
    private String country;

    @Size(max = 255, message = "Website must be at most 255 characters")
    private String website;

    /** Update only: the version the client loaded. An older version means someone else saved in between. */
    private Long version;
}
