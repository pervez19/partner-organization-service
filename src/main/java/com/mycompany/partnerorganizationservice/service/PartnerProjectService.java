package com.mycompany.partnerorganizationservice.service;

import com.mycompany.partnerorganizationservice.dto.AssignmentDTO;
import com.mycompany.partnerorganizationservice.dto.AssignmentRequest;
import com.mycompany.partnerorganizationservice.dto.ListFilters.AssignmentFilter;
import com.mycompany.partnerorganizationservice.dto.PageQuery;
import com.mycompany.partnerorganizationservice.dto.PageResponse;
import com.mycompany.partnerorganizationservice.security.CurrentUser;

public interface PartnerProjectService {

    /** Assigns request.partnerId to request.projectId. */
    AssignmentDTO assign(CurrentUser user, AssignmentRequest request);

    /** Changes the active assignment of request.partnerId to request.projectId. */
    AssignmentDTO update(CurrentUser user, AssignmentRequest request);

    /** Sets the active assignment to REMOVED (kept as history). */
    void remove(CurrentUser user, Long partnerId, Long projectId);

    PageResponse<AssignmentDTO> findAll(String accountId, AssignmentFilter filter, PageQuery pageQuery);

    /** Active assignments of one partner (its projects). */
    PageResponse<AssignmentDTO> findProjectsOfPartner(String accountId, Long partnerId, AssignmentFilter filter, PageQuery pageQuery);

    /** Active assignments of one project (its partners). */
    PageResponse<AssignmentDTO> findPartnersOfProject(String accountId, Long projectId, AssignmentFilter filter, PageQuery pageQuery);
}
