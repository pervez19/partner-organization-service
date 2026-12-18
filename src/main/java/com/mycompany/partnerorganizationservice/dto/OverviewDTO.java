package com.mycompany.partnerorganizationservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** GET /api/v1/partner-dashboard/overview: counts for the stat cards. */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OverviewDTO {
    private long totalPartners;
    private long activePartners;
    private long inactivePartners;
    private long suspendedPartners;
    private long totalProjects;
    private long plannedProjects;
    private long ongoingProjects;
    private long completedProjects;
    private long onHoldProjects;
    private long cancelledProjects;
}
