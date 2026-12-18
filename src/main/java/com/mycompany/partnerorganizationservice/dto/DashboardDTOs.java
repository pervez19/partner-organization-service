package com.mycompany.partnerorganizationservice.dto;

import java.util.List;

/** Answers of the /api/v1/partner-dashboard endpoints. */
public final class DashboardDTOs {

    private DashboardDTOs() {
    }

    /** GET /overview: counts for the stat cards. */
    public record Overview(
            long totalPartners,
            long activePartners,
            long inactivePartners,
            long suspendedPartners,
            long totalProjects,
            long plannedProjects,
            long ongoingProjects,
            long completedProjects,
            long onHoldProjects,
            long cancelledProjects
    ) {
    }

    /** One bar of a chart, e.g. { "label": "ONGOING", "count": 12 }. */
    public record LabelCount(String label, long count) {
    }

    /** One partner and how many active projects it works on. */
    public record PartnerCount(Long partnerId, String partnerName, long count) {
    }

    /** GET /project-statistics */
    public record ProjectStatistics(List<LabelCount> byStatus, List<PartnerCount> byPartner) {
    }

    /** GET /recent */
    public record Recent(List<PartnerDTO> recentPartners, List<ProjectDTO> recentProjects) {
    }
}
