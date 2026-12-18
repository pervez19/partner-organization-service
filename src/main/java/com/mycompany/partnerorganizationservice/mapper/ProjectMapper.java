package com.mycompany.partnerorganizationservice.mapper;

import com.mycompany.partnerorganizationservice.dto.ProjectDTO;
import com.mycompany.partnerorganizationservice.dto.ProjectRequest;
import com.mycompany.partnerorganizationservice.entity.ProjectEntity;
import lombok.experimental.UtilityClass;

@UtilityClass
public class ProjectMapper {

    public EntityDtoMapper<ProjectEntity, ProjectDTO> entityToDto() {
        return entity -> new ProjectDTO()
                .setId(entity.getId())
                .setProjectName(entity.getProjectName())
                .setProjectCode(entity.getProjectCode())
                .setDescription(entity.getDescription())
                .setStartDate(entity.getStartDate())
                .setEndDate(entity.getEndDate())
                .setStatus(entity.getStatus())
                .setBudget(entity.getBudget())
                .setFundingSource(entity.getFundingSource())
                .setLocation(entity.getLocation())
                .setVersion(entity.getVersion())
                .setCreatedBy(entity.getCreatedBy())
                .setCreatedAt(entity.getCreatedAt())
                .setUpdatedBy(entity.getUpdatedBy())
                .setUpdatedAt(entity.getUpdatedAt());
    }

    /** Copies the editable fields. id, accountId, version and audit columns are never taken from the client. */
    public void copyToEntity(ProjectRequest request, ProjectEntity entity) {
        entity.setProjectName(MapperUtils.clean(request.getProjectName()));
        entity.setProjectCode(MapperUtils.clean(request.getProjectCode()));
        entity.setDescription(MapperUtils.clean(request.getDescription()));
        entity.setStartDate(request.getStartDate());
        entity.setEndDate(request.getEndDate());
        entity.setStatus(request.getStatus());
        entity.setBudget(request.getBudget());
        entity.setFundingSource(MapperUtils.clean(request.getFundingSource()));
        entity.setLocation(MapperUtils.clean(request.getLocation()));
    }
}
