package com.mycompany.partnerorganizationservice.mapper;

import com.mycompany.partnerorganizationservice.dto.ProjectDTO;
import com.mycompany.partnerorganizationservice.dto.ProjectRequest;
import com.mycompany.partnerorganizationservice.entity.ProjectEntity;

import static com.mycompany.partnerorganizationservice.mapper.MapperUtils.clean;

public final class ProjectMapper {

    public static ProjectDTO toDto(ProjectEntity entity) {
        ProjectDTO dto = new ProjectDTO();
        dto.setId(entity.getId());
        dto.setProjectName(entity.getProjectName());
        dto.setProjectCode(entity.getProjectCode());
        dto.setDescription(entity.getDescription());
        dto.setStartDate(entity.getStartDate());
        dto.setEndDate(entity.getEndDate());
        dto.setStatus(entity.getStatus());
        dto.setBudget(entity.getBudget());
        dto.setFundingSource(entity.getFundingSource());
        dto.setLocation(entity.getLocation());
        dto.setVersion(entity.getVersion());
        dto.setCreatedBy(entity.getCreatedBy());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedBy(entity.getUpdatedBy());
        dto.setUpdatedAt(entity.getUpdatedAt());
        return dto;
    }

    /** Copies the editable fields. id, accountId, version and audit columns are never taken from the client. */
    public static void copyToEntity(ProjectRequest request, ProjectEntity entity) {
        entity.setProjectName(clean(request.getProjectName()));
        entity.setProjectCode(clean(request.getProjectCode()));
        entity.setDescription(clean(request.getDescription()));
        entity.setStartDate(request.getStartDate());
        entity.setEndDate(request.getEndDate());
        entity.setStatus(request.getStatus());
        entity.setBudget(request.getBudget());
        entity.setFundingSource(clean(request.getFundingSource()));
        entity.setLocation(clean(request.getLocation()));
    }
}
