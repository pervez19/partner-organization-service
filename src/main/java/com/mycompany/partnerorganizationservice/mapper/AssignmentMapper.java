package com.mycompany.partnerorganizationservice.mapper;

import com.mycompany.partnerorganizationservice.dto.AssignmentDTO;
import com.mycompany.partnerorganizationservice.entity.PartnerProjectEntity;
import lombok.experimental.UtilityClass;

@UtilityClass
public class AssignmentMapper {

    /** Reads partner and project too: callers must have loaded them (the repository list methods do). */
    public EntityDtoMapper<PartnerProjectEntity, AssignmentDTO> entityToDto() {
        return entity -> new AssignmentDTO()
                .setId(entity.getId())
                .setPartnerId(entity.getPartner().getId())
                .setPartnerName(entity.getPartner().getOrganizationName())
                .setPartnerCode(entity.getPartner().getOrganizationCode())
                .setProjectId(entity.getProject().getId())
                .setProjectName(entity.getProject().getProjectName())
                .setProjectCode(entity.getProject().getProjectCode())
                .setRelationshipType(entity.getRelationshipType())
                .setAssignedDate(entity.getAssignedDate())
                .setRemarks(entity.getRemarks())
                .setStatus(entity.getStatus())
                .setCreatedBy(entity.getCreatedBy())
                .setCreatedAt(entity.getCreatedAt())
                .setUpdatedAt(entity.getUpdatedAt());
    }
}
