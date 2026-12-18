package com.mycompany.partnerorganizationservice.dto;

import com.mycompany.partnerorganizationservice.enums.AssignmentStatus;
import com.mycompany.partnerorganizationservice.enums.AuditAction;
import com.mycompany.partnerorganizationservice.enums.AuditEntityType;
import com.mycompany.partnerorganizationservice.enums.OrganizationType;
import com.mycompany.partnerorganizationservice.enums.PartnerStatus;
import com.mycompany.partnerorganizationservice.enums.ProjectStatus;
import com.mycompany.partnerorganizationservice.enums.RelationshipType;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/**
 * Filter query parameters of the list endpoints, one small class per list. Every field is optional;
 * an empty field means "do not filter on it". Spring fills them from the query string by name.
 */
public final class ListFilters {

    private ListFilters() {
    }

    /** GET /api/v1/partners?search=&status=&organizationType= */
    @Data
    public static class PartnerFilter {
        private String search;
        private PartnerStatus status;
        private OrganizationType organizationType;
    }

    /** GET /api/v1/projects?search=&status=&startDateFrom=&startDateTo=&partnerId= */
    @Data
    public static class ProjectFilter {
        private String search;
        private ProjectStatus status;
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        private LocalDate startDateFrom;
        @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
        private LocalDate startDateTo;
        private Long partnerId;
    }

    /** GET /api/v1/partner-projects?search=&partnerId=&projectId=&relationshipType=&status= */
    @Data
    public static class AssignmentFilter {
        private String search;
        private Long partnerId;
        private Long projectId;
        private RelationshipType relationshipType;
        private AssignmentStatus status = AssignmentStatus.ACTIVE;
    }

    /** GET /api/v1/audit-logs?search=&entityType=&action=&entityId=&performedById= */
    @Data
    public static class AuditLogFilter {
        private String search;
        private Long performedById;
        private AuditEntityType entityType;
        private AuditAction action;
        private Long entityId;
    }
}
