package com.mycompany.partnerorganizationservice.controller;

import com.mycompany.partnerorganizationservice.dto.AssignmentDTO;
import com.mycompany.partnerorganizationservice.dto.ListFilters.AssignmentFilter;
import com.mycompany.partnerorganizationservice.dto.ListFilters.PartnerFilter;
import com.mycompany.partnerorganizationservice.dto.PageQuery;
import com.mycompany.partnerorganizationservice.dto.PageResponse;
import com.mycompany.partnerorganizationservice.dto.PartnerDTO;
import com.mycompany.partnerorganizationservice.dto.PartnerRequest;
import com.mycompany.partnerorganizationservice.dto.Response;
import com.mycompany.partnerorganizationservice.helper.AuthorizationConstants;
import com.mycompany.partnerorganizationservice.security.CurrentUser;
import com.mycompany.partnerorganizationservice.service.PartnerProjectService;
import com.mycompany.partnerorganizationservice.service.PartnerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

/**
 * Same account handling as authentication-services:
 * <ul>
 *   <li>{accountId} in the URL must be the signed-in user's account - checked by AccountIdInterceptor (403)</li>
 *   <li>accountId in the body must be the signed-in user's account - checked by @PreAuthorize (403)</li>
 * </ul>
 */
@RestController
@RequestMapping("/api/v1/partners")
@RequiredArgsConstructor
public class PartnerRestController {

    private final PartnerService partnerService;
    private final PartnerProjectService partnerProjectService;

    @PreAuthorize("hasAnyAuthority(" + AuthorizationConstants.CREATE_PARTNER + ") and #request.accountId == principal.accountId")
    @PostMapping
    public ResponseEntity<Response<PartnerDTO>> create(@AuthenticationPrincipal CurrentUser user,
                                                       @RequestBody @Valid PartnerRequest request) {
        PartnerDTO created = partnerService.create(user, request);
        return ResponseEntity
                .created(ServletUriComponentsBuilder.fromCurrentRequest()
                        .path("/account/{accountId}/{id}").buildAndExpand(request.getAccountId(), created.getId()).toUri())
                .body(Response.success("Partner created successfully", created));
    }

    @PreAuthorize("hasAnyAuthority(" + AuthorizationConstants.UPDATE_PARTNER + ") and #request.accountId == principal.accountId")
    @PutMapping("/{id}")
    public Response<PartnerDTO> update(@AuthenticationPrincipal CurrentUser user, @PathVariable Long id,
                                       @RequestBody @Valid PartnerRequest request) {
        return Response.success("Partner updated successfully", partnerService.update(user, id, request));
    }

    @PreAuthorize("hasAnyAuthority(" + AuthorizationConstants.READ_PARTNERS + ")")
    @GetMapping("/account/{accountId}")
    public Response<PageResponse<PartnerDTO>> findAll(@PathVariable String accountId, PartnerFilter filter, PageQuery pageQuery) {
        return Response.success("Partners loaded", partnerService.findAll(accountId, filter, pageQuery));
    }

    @PreAuthorize("hasAnyAuthority(" + AuthorizationConstants.READ_PARTNERS + ")")
    @GetMapping("/account/{accountId}/{id}")
    public Response<PartnerDTO> findById(@PathVariable String accountId, @PathVariable Long id) {
        return Response.success("Partner loaded", partnerService.findById(accountId, id));
    }

    @PreAuthorize("hasAnyAuthority(" + AuthorizationConstants.DELETE_PARTNER + ")")
    @DeleteMapping("/account/{accountId}/{id}")
    public Response<Void> delete(@AuthenticationPrincipal CurrentUser user, @PathVariable String accountId,
                                 @PathVariable Long id) {
        partnerService.delete(user, id);
        return Response.success("Partner deleted successfully", null);
    }

    /** The projects this partner actively works on. */
    @PreAuthorize("hasAnyAuthority(" + AuthorizationConstants.READ_PARTNER_PROJECTS + ")")
    @GetMapping("/account/{accountId}/{partnerId}/projects")
    public Response<PageResponse<AssignmentDTO>> projectsOfPartner(@PathVariable String accountId, @PathVariable Long partnerId,
                                                                   AssignmentFilter filter, PageQuery pageQuery) {
        return Response.success("Projects of partner loaded",
                partnerProjectService.findProjectsOfPartner(accountId, partnerId, filter, pageQuery));
    }
}
