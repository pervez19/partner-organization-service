package com.mycompany.partnerorganizationservice.dto;

import com.mycompany.partnerorganizationservice.enums.RelationshipType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.LocalDate;

/** Body of POST and PUT /api/v1/partner-projects. partnerId + projectId identify the assignment. */
@Data
public class AssignmentRequest {

    /** The signed-in user's account. @PreAuthorize rejects (403) any other value. */
    @NotBlank(message = "Account id is required")
    private String accountId;

    @NotNull(message = "Partner is required")
    private Long partnerId;

    @NotNull(message = "Project is required")
    private Long projectId;

    @NotNull(message = "Relationship type is required")
    private RelationshipType relationshipType;

    /** Optional: today when empty. */
    private LocalDate assignedDate;

    @Size(max = 500, message = "Remarks must be at most 500 characters")
    private String remarks;
}
