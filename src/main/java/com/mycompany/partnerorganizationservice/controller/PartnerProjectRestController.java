package com.mycompany.partnerorganizationservice.controller;

import com.mycompany.partnerorganizationservice.dto.AssignmentDTO;
import com.mycompany.partnerorganizationservice.dto.AssignmentRequest;
import com.mycompany.partnerorganizationservice.dto.ListFilters.AssignmentFilter;
import com.mycompany.partnerorganizationservice.dto.PageQuery;
import com.mycompany.partnerorganizationservice.dto.PageResponse;
import com.mycompany.partnerorganizationservice.dto.Response;
import com.mycompany.partnerorganizationservice.helper.AuthorizationConstants;
import com.mycompany.partnerorganizationservice.security.CurrentUser;
import com.mycompany.partnerorganizationservice.service.PartnerProjectService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Which partners work on which projects.
 * Account handling as in PartnerRestController: {accountId} in the URL or accountId in the body must be the user's.
 */
@RestController
@RequestMapping("/api/v1/partner-projects")
@RequiredArgsConstructor
public class PartnerProjectRestController {

    private final PartnerProjectService partnerProjectService;

    @PreAuthorize("hasAnyAuthority(" + AuthorizationConstants.ASSIGN_PARTNER_PROJECT + ") and #request.accountId == principal.accountId")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Response<AssignmentDTO> assign(@AuthenticationPrincipal CurrentUser user,
                                          @RequestBody @Valid AssignmentRequest request) {
        return Response.success("Partner assigned to project", partnerProjectService.assign(user, request));
    }

    @PreAuthorize("hasAnyAuthority(" + AuthorizationConstants.UPDATE_PARTNER_PROJECT + ") and #request.accountId == principal.accountId")
    @PutMapping
    public Response<AssignmentDTO> update(@AuthenticationPrincipal CurrentUser user,
                                          @RequestBody @Valid AssignmentRequest request) {
        return Response.success("Assignment updated", partnerProjectService.update(user, request));
    }

    @PreAuthorize("hasAnyAuthority(" + AuthorizationConstants.REMOVE_PARTNER_PROJECT + ")")
    @DeleteMapping("/account/{accountId}/partners/{partnerId}/projects/{projectId}")
    public Response<Void> remove(@AuthenticationPrincipal CurrentUser user, @PathVariable String accountId,
                                 @PathVariable Long partnerId, @PathVariable Long projectId) {
        partnerProjectService.remove(user, partnerId, projectId);
        return Response.success("Partner removed from project", null);
    }

    @PreAuthorize("hasAnyAuthority(" + AuthorizationConstants.READ_PARTNER_PROJECTS + ")")
    @GetMapping("/account/{accountId}")
    public Response<PageResponse<AssignmentDTO>> findAll(@PathVariable String accountId,
                                                         AssignmentFilter filter, PageQuery pageQuery) {
        return Response.success("Assignments loaded", partnerProjectService.findAll(accountId, filter, pageQuery));
    }
}
