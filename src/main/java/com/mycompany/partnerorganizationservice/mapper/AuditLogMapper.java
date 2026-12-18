package com.mycompany.partnerorganizationservice.mapper;

import com.mycompany.partnerorganizationservice.dto.AuditLogDTO;
import com.mycompany.partnerorganizationservice.entity.AuditLogEntity;
import lombok.experimental.UtilityClass;

@UtilityClass
public class AuditLogMapper {

    public EntityDtoMapper<AuditLogEntity, AuditLogDTO> entityToDto() {
        return entity -> new AuditLogDTO()
                .setId(entity.getId())
                .setEntityType(entity.getEntityType())
                .setEntityId(entity.getEntityId())
                .setAction(entity.getAction())
                .setOldValues(entity.getOldValues())
                .setNewValues(entity.getNewValues())
                .setPerformedById(entity.getPerformedById())
                .setPerformedBy(entity.getPerformedBy())
                .setPerformedAt(entity.getPerformedAt());
    }
}
