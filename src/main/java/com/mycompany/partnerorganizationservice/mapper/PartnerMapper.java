package com.mycompany.partnerorganizationservice.mapper;

import com.mycompany.partnerorganizationservice.dto.PartnerDTO;
import com.mycompany.partnerorganizationservice.dto.PartnerRequest;
import com.mycompany.partnerorganizationservice.entity.PartnerEntity;
import lombok.experimental.UtilityClass;

@UtilityClass
public class PartnerMapper {

    public EntityDtoMapper<PartnerEntity, PartnerDTO> entityToDto() {
        return entity -> new PartnerDTO()
                .setId(entity.getId())
                .setOrganizationName(entity.getOrganizationName())
                .setOrganizationCode(entity.getOrganizationCode())
                .setOrganizationType(entity.getOrganizationType())
                .setDescription(entity.getDescription())
                .setContactPerson(entity.getContactPerson())
                .setEmail(entity.getEmail())
                .setPhone(entity.getPhone())
                .setAddress(entity.getAddress())
                .setCountry(entity.getCountry())
                .setWebsite(entity.getWebsite())
                .setStatus(entity.getStatus())
                .setVersion(entity.getVersion())
                .setCreatedBy(entity.getCreatedBy())
                .setCreatedAt(entity.getCreatedAt())
                .setUpdatedBy(entity.getUpdatedBy())
                .setUpdatedAt(entity.getUpdatedAt());
    }

    /** Copies the editable fields. id, accountId, version and audit columns are never taken from the client. */
    public void copyToEntity(PartnerRequest request, PartnerEntity entity) {
        entity.setOrganizationName(MapperUtils.clean(request.getOrganizationName()));
        entity.setOrganizationCode(MapperUtils.clean(request.getOrganizationCode()));
        entity.setOrganizationType(request.getOrganizationType());
        entity.setDescription(MapperUtils.clean(request.getDescription()));
        entity.setContactPerson(MapperUtils.clean(request.getContactPerson()));
        entity.setEmail(MapperUtils.clean(request.getEmail()));
        entity.setPhone(MapperUtils.clean(request.getPhone()));
        entity.setAddress(MapperUtils.clean(request.getAddress()));
        entity.setCountry(MapperUtils.clean(request.getCountry()));
        entity.setWebsite(MapperUtils.clean(request.getWebsite()));
        entity.setStatus(request.getStatus());
    }
}
