package com.mycompany.partnerorganizationservice.filter;

import com.mycompany.partnerorganizationservice.enums.AssignmentStatus;
import com.mycompany.partnerorganizationservice.enums.RelationshipType;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** GET /api/v1/partner-projects?search=&partnerId=&projectId=&relationshipType=&status= (+ paging). Empty field = no filter. */
@Data
@EqualsAndHashCode(callSuper = true)
public class AssignmentFilter extends Pagination {
    private String search;
    private Long partnerId;
    private Long projectId;
    private RelationshipType relationshipType;
    private AssignmentStatus status = AssignmentStatus.ACTIVE;
}
