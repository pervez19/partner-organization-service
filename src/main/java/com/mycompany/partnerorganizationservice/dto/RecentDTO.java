package com.mycompany.partnerorganizationservice.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** GET /api/v1/partner-dashboard/recent */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RecentDTO {
    private List<PartnerDTO> recentPartners;
    private List<ProjectDTO> recentProjects;
}
