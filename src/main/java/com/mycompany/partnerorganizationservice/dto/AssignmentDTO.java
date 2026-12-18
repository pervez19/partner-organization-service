package com.mycompany.partnerorganizationservice.dto;

import com.mycompany.partnerorganizationservice.enums.AssignmentStatus;
import com.mycompany.partnerorganizationservice.enums.RelationshipType;
import lombok.Data;
import lombok.experimental.Accessors;

import java.time.LocalDate;

/** A partner-project assignment, with the names and codes the lists need (no second request per row). */
@Data
@Accessors(chain = true)
public class AssignmentDTO {
    private Long id;
    private Long partnerId;
    private String partnerName;
    private String partnerCode;
    private Long projectId;
    private String projectName;
    private String projectCode;
    private RelationshipType relationshipType;
    private LocalDate assignedDate;
    private String remarks;
    private AssignmentStatus status;
    private String createdBy;
    private Long createdAt;
    private Long updatedAt;
}
