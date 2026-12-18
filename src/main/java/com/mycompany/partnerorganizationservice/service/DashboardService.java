package com.mycompany.partnerorganizationservice.service;

import com.mycompany.partnerorganizationservice.dto.OverviewDTO;
import com.mycompany.partnerorganizationservice.dto.ProjectStatisticsDTO;
import com.mycompany.partnerorganizationservice.dto.RecentDTO;

/** Statistics of one account. Everything is counted by the database, never by loading all rows. */
public interface DashboardService {

    OverviewDTO overview(String accountId);

    ProjectStatisticsDTO projectStatistics(String accountId);

    RecentDTO recent(String accountId);
}
