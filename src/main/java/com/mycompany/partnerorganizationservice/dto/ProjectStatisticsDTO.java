package com.mycompany.partnerorganizationservice.dto;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** GET /api/v1/partner-dashboard/project-statistics */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ProjectStatisticsDTO {
    private List<LabelCountDTO> byStatus;
    private List<PartnerCountDTO> byPartner;
}
