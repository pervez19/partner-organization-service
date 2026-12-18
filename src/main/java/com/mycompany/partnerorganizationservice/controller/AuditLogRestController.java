package com.mycompany.partnerorganizationservice.controller;

import com.mycompany.partnerorganizationservice.dto.AuditLogDTO;
import com.mycompany.partnerorganizationservice.dto.ListFilters.AuditLogFilter;
import com.mycompany.partnerorganizationservice.dto.PageQuery;
import com.mycompany.partnerorganizationservice.dto.PageResponse;
import com.mycompany.partnerorganizationservice.dto.Response;
import com.mycompany.partnerorganizationservice.helper.AuthorizationConstants;
import com.mycompany.partnerorganizationservice.service.AuditLogService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Read only on purpose: audit logs are written by the services, and nobody can change or delete them.
 * {accountId} must be the signed-in user's account (AccountIdInterceptor).
 */
@RestController
@RequestMapping("/api/v1/audit-logs")
@RequiredArgsConstructor
public class AuditLogRestController {

    private final AuditLogService auditLogService;

    @PreAuthorize("hasAnyAuthority(" + AuthorizationConstants.READ_AUDIT_LOGS + ")")
    @GetMapping("/account/{accountId}")
    public Response<PageResponse<AuditLogDTO>> findAll(@PathVariable String accountId, AuditLogFilter filter, PageQuery pageQuery) {
        return Response.success("Audit logs loaded", auditLogService.findAll(accountId, filter, pageQuery));
    }
}
