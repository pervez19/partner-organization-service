package com.mycompany.partnerorganizationservice.controller;

import com.mycompany.partnerorganizationservice.dto.AssignmentDTO;
import com.mycompany.partnerorganizationservice.dto.ListFilters.AssignmentFilter;
import com.mycompany.partnerorganizationservice.dto.ListFilters.ProjectFilter;
import com.mycompany.partnerorganizationservice.dto.PageQuery;
import com.mycompany.partnerorganizationservice.dto.PageResponse;
import com.mycompany.partnerorganizationservice.dto.ProjectDTO;
import com.mycompany.partnerorganizationservice.dto.ProjectRequest;
import com.mycompany.partnerorganizationservice.dto.Response;
import com.mycompany.partnerorganizationservice.helper.AuthorizationConstants;
import com.mycompany.partnerorganizationservice.security.CurrentUser;
import com.mycompany.partnerorganizationservice.service.PartnerProjectService;
import com.mycompany.partnerorganizationservice.service.ProjectService;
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

/** Account handling as in PartnerRestController: {accountId} in the URL or accountId in the body must be the user's. */
@RestController
@RequestMapping("/api/v1/projects")
@RequiredArgsConstructor
public class ProjectRestController {

    private final ProjectService projectService;
    private final PartnerProjectService partnerProjectService;

    @PreAuthorize("hasAnyAuthority(" + AuthorizationConstants.CREATE_PROJECT + ") and #request.accountId == principal.accountId")
    @PostMapping
    public ResponseEntity<Response<ProjectDTO>> create(@AuthenticationPrincipal CurrentUser user,
                                                       @RequestBody @Valid ProjectRequest request) {
        ProjectDTO created = projectService.create(user, request);
        return ResponseEntity
                .created(ServletUriComponentsBuilder.fromCurrentRequest()
                        .path("/account/{accountId}/{id}").buildAndExpand(request.getAccountId(), created.getId()).toUri())
                .body(Response.success("Project created successfully", created));
    }

    @PreAuthorize("hasAnyAuthority(" + AuthorizationConstants.UPDATE_PROJECT + ") and #request.accountId == principal.accountId")
    @PutMapping("/{id}")
    public Response<ProjectDTO> update(@AuthenticationPrincipal CurrentUser user, @PathVariable Long id,
                                       @RequestBody @Valid ProjectRequest request) {
        return Response.success("Project updated successfully", projectService.update(user, id, request));
    }

    @PreAuthorize("hasAnyAuthority(" + AuthorizationConstants.READ_PROJECTS + ")")
    @GetMapping("/account/{accountId}")
    public Response<PageResponse<ProjectDTO>> findAll(@PathVariable String accountId, ProjectFilter filter, PageQuery pageQuery) {
        return Response.success("Projects loaded", projectService.findAll(accountId, filter, pageQuery));
    }

    @PreAuthorize("hasAnyAuthority(" + AuthorizationConstants.READ_PROJECTS + ")")
    @GetMapping("/account/{accountId}/{id}")
    public Response<ProjectDTO> findById(@PathVariable String accountId, @PathVariable Long id) {
        return Response.success("Project loaded", projectService.findById(accountId, id));
    }

    @PreAuthorize("hasAnyAuthority(" + AuthorizationConstants.DELETE_PROJECT + ")")
    @DeleteMapping("/account/{accountId}/{id}")
    public Response<Void> delete(@AuthenticationPrincipal CurrentUser user, @PathVariable String accountId,
                                 @PathVariable Long id) {
        projectService.delete(user, id);
        return Response.success("Project deleted successfully", null);
    }

    /** The partners actively working on this project. */
    @PreAuthorize("hasAnyAuthority(" + AuthorizationConstants.READ_PARTNER_PROJECTS + ")")
    @GetMapping("/account/{accountId}/{projectId}/partners")
    public Response<PageResponse<AssignmentDTO>> partnersOfProject(@PathVariable String accountId, @PathVariable Long projectId,
                                                                   AssignmentFilter filter, PageQuery pageQuery) {
        return Response.success("Partners of project loaded",
                partnerProjectService.findPartnersOfProject(accountId, projectId, filter, pageQuery));
    }
}
