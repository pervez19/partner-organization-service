package com.mycompany.partnerorganizationservice.service;

import com.mycompany.partnerorganizationservice.dto.ListFilters.ProjectFilter;
import com.mycompany.partnerorganizationservice.dto.PageQuery;
import com.mycompany.partnerorganizationservice.dto.PageResponse;
import com.mycompany.partnerorganizationservice.dto.ProjectDTO;
import com.mycompany.partnerorganizationservice.dto.ProjectRequest;
import com.mycompany.partnerorganizationservice.entity.ProjectEntity;
import com.mycompany.partnerorganizationservice.security.CurrentUser;

public interface ProjectService {

    ProjectDTO create(CurrentUser user, ProjectRequest request);

    ProjectDTO update(CurrentUser user, Long id, ProjectRequest request);

    ProjectDTO findById(String accountId, Long id);

    PageResponse<ProjectDTO> findAll(String accountId, ProjectFilter filter, PageQuery pageQuery);

    /** Soft delete; the project's active partner assignments are removed too. */
    void delete(CurrentUser user, Long id);

    /** For other services: the project of this account, or DataNotFoundException. */
    ProjectEntity getProjectInAccount(String accountId, Long id);
}
