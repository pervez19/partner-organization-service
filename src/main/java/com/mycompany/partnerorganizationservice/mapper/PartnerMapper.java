package com.mycompany.partnerorganizationservice.mapper;

import com.mycompany.partnerorganizationservice.dto.PartnerDTO;
import com.mycompany.partnerorganizationservice.dto.PartnerRequest;
import com.mycompany.partnerorganizationservice.entity.PartnerEntity;

import static com.mycompany.partnerorganizationservice.mapper.MapperUtils.clean;

public final class PartnerMapper {

    public static PartnerDTO toDto(PartnerEntity entity) {
        PartnerDTO dto = new PartnerDTO();
        dto.setId(entity.getId());
        dto.setOrganizationName(entity.getOrganizationName());
        dto.setOrganizationCode(entity.getOrganizationCode());
        dto.setOrganizationType(entity.getOrganizationType());
        dto.setDescription(entity.getDescription());
        dto.setContactPerson(entity.getContactPerson());
        dto.setEmail(entity.getEmail());
        dto.setPhone(entity.getPhone());
        dto.setAddress(entity.getAddress());
        dto.setCountry(entity.getCountry());
        dto.setWebsite(entity.getWebsite());
        dto.setStatus(entity.getStatus());
        dto.setVersion(entity.getVersion());
        dto.setCreatedBy(entity.getCreatedBy());
        dto.setCreatedAt(entity.getCreatedAt());
        dto.setUpdatedBy(entity.getUpdatedBy());
        dto.setUpdatedAt(entity.getUpdatedAt());
        return dto;
    }

    /** Copies the editable fields. id, accountId, version and audit columns are never taken from the client. */
    public static void copyToEntity(PartnerRequest request, PartnerEntity entity) {
        entity.setOrganizationName(clean(request.getOrganizationName()));
        entity.setOrganizationCode(clean(request.getOrganizationCode()));
        entity.setOrganizationType(request.getOrganizationType());
        entity.setDescription(clean(request.getDescription()));
        entity.setContactPerson(clean(request.getContactPerson()));
        entity.setEmail(clean(request.getEmail()));
        entity.setPhone(clean(request.getPhone()));
        entity.setAddress(clean(request.getAddress()));
        entity.setCountry(clean(request.getCountry()));
        entity.setWebsite(clean(request.getWebsite()));
        entity.setStatus(request.getStatus());
    }
}
