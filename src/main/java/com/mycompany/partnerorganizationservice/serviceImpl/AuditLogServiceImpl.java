package com.mycompany.partnerorganizationservice.serviceImpl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.mycompany.partnerorganizationservice.dto.AuditLogDTO;
import com.mycompany.partnerorganizationservice.dto.ListFilters.AuditLogFilter;
import com.mycompany.partnerorganizationservice.dto.PageQuery;
import com.mycompany.partnerorganizationservice.dto.PageResponse;
import com.mycompany.partnerorganizationservice.entity.AuditLogEntity;
import com.mycompany.partnerorganizationservice.enums.AuditAction;
import com.mycompany.partnerorganizationservice.enums.AuditEntityType;
import com.mycompany.partnerorganizationservice.repository.AuditLogRepository;
import com.mycompany.partnerorganizationservice.security.CurrentUser;
import com.mycompany.partnerorganizationservice.service.AuditLogService;
import com.mycompany.partnerorganizationservice.specification.AuditLogSpecification;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;

@Service
@RequiredArgsConstructor
public class AuditLogServiceImpl implements AuditLogService {

    private static final Set<String> SORT_FIELDS = Set.of("performedAt");

    private final AuditLogRepository auditLogRepository;
    private final ObjectMapper objectMapper;

    @Override
    @Transactional(propagation = Propagation.MANDATORY) // must run inside the transaction of the change it records
    public void record(CurrentUser user, AuditEntityType entityType, Long entityId, AuditAction action,
                       Object before, Object after) {
        AuditLogEntity log = new AuditLogEntity();
        log.setAccountId(user.getAccountId());
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        log.setAction(action);
        log.setOldValues(toJson(before));
        log.setNewValues(toJson(after));
        log.setPerformedById(user.getUserId());
        log.setPerformedBy(user.getEmail());
        log.setPerformedAt(System.currentTimeMillis());
        auditLogRepository.save(log);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AuditLogDTO> findAll(String accountId, AuditLogFilter filter, PageQuery pageQuery) {
        return PageResponse.of(
                auditLogRepository.findAll(AuditLogSpecification.build(accountId, filter),
                        pageQuery.toPageable(SORT_FIELDS, "performedAt")),
                log -> new AuditLogDTO(log.getId(), log.getEntityType(), log.getEntityId(), log.getAction(),
                        log.getOldValues(), log.getNewValues(), log.getPerformedById(), log.getPerformedBy(),
                        log.getPerformedAt()));
    }

    private String toJson(Object value) {
        if (value == null) {
            return null;
        }
        try {
            return objectMapper.writeValueAsString(value);
        } catch (JsonProcessingException e) {
            // Our own DTOs always serialize; failing here should roll back the change rather than lose its audit entry.
            throw new IllegalStateException("Could not write audit log", e);
        }
    }
}
