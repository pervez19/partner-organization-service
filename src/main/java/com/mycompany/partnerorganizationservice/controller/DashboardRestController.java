package com.mycompany.partnerorganizationservice.controller;

import com.mycompany.partnerorganizationservice.dto.DashboardDTOs.Overview;
import com.mycompany.partnerorganizationservice.dto.DashboardDTOs.ProjectStatistics;
import com.mycompany.partnerorganizationservice.dto.DashboardDTOs.Recent;
import com.mycompany.partnerorganizationservice.dto.Response;
import com.mycompany.partnerorganizationservice.helper.AuthorizationConstants;
import com.mycompany.partnerorganizationservice.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * "partner-dashboard", not "dashboard": the gateway routes by path, and other services may want a dashboard too.
 * {accountId} must be the signed-in user's account (AccountIdInterceptor).
 */
@RestController
@RequestMapping("/api/v1/partner-dashboard/account/{accountId}")
@RequiredArgsConstructor
@PreAuthorize("hasAnyAuthority(" + AuthorizationConstants.READ_PARTNER_DASHBOARD + ")")
public class DashboardRestController {

    private final DashboardService dashboardService;

    @GetMapping("/overview")
    public Response<Overview> overview(@PathVariable String accountId) {
        return Response.success("Overview loaded", dashboardService.overview(accountId));
    }

    @GetMapping("/project-statistics")
    public Response<ProjectStatistics> projectStatistics(@PathVariable String accountId) {
        return Response.success("Project statistics loaded", dashboardService.projectStatistics(accountId));
    }

    @GetMapping("/recent")
    public Response<Recent> recent(@PathVariable String accountId) {
        return Response.success("Recent items loaded", dashboardService.recent(accountId));
    }
}
