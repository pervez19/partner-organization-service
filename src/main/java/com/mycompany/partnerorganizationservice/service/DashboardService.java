package com.mycompany.partnerorganizationservice.service;

import com.mycompany.partnerorganizationservice.dto.DashboardDTOs.Overview;
import com.mycompany.partnerorganizationservice.dto.DashboardDTOs.ProjectStatistics;
import com.mycompany.partnerorganizationservice.dto.DashboardDTOs.Recent;

/** Statistics of one account. Everything is counted by the database, never by loading all rows. */
public interface DashboardService {

    Overview overview(String accountId);

    ProjectStatistics projectStatistics(String accountId);

    Recent recent(String accountId);
}
