package com.mycompany.partnerorganizationservice.mapper;

import com.mycompany.partnerorganizationservice.dto.AssignmentDTO;
import com.mycompany.partnerorganizationservice.entity.PartnerProjectEntity;

public final class AssignmentMapper {

    /** Reads partner and project too: callers must have loaded them (the repository list methods do). */
    public static AssignmentDTO toDto(PartnerProjectEntity entity) {
        AssignmentDTO dto = new AssignmentDTO();
        dto.setId(entity.getId());
        dto.setPartnerId(entity.getPartner().getId());
        dto.setPartnerName(entity.getPartner().getOrganizationName());
        dto.setPartnerCode(entity.getPartner().getOrganizationCode());
        dto.setProjectId(entity.getProject().getId());
        dto.setProjectName(entity.getProject().getProjectName());
        dto.setProjectCode(entity.getProject().getProjectCode());
        dto.setRelationshipType(entity.getRelationshipType());
        dto.setAssignedDate(entity.getAssignedDate());
        dto.setRemarks(entity.getRemarks());
        dto.setStatus(entity.getStatus());
        dto.setCreatedBy(entity.getCreatedBy());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedAt(entity.getUpdatedAt());
        return dto;
    }
}
