package com.mycompany.partnerorganizationservice.repository;

import com.mycompany.partnerorganizationservice.entity.AuditLogEntity;
import com.mycompany.partnerorganizationservice.filter.AuditLogFilter;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;

public class AuditLogRepositoryCustomImpl implements AuditLogRepositoryCustom {

    @PersistenceContext
    private final EntityManager entityManager;

    public AuditLogRepositoryCustomImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public Page<AuditLogEntity> search(String accountId, AuditLogFilter filter, Pageable pageable) {
        return where(accountId, filter).page(entityManager, "select a from AuditLogEntity a",
                "select count(a) from AuditLogEntity a", "a", AuditLogEntity.class, pageable);
    }

    @Override
    public List<AuditLogEntity> search(String accountId, AuditLogFilter filter, Sort sort) {
        return where(accountId, filter).list(entityManager, "select a from AuditLogEntity a", "a", AuditLogEntity.class, sort);
    }

    private static JpqlSearch where(String accountId, AuditLogFilter filter) {
        // always: only this account
        JpqlSearch search = new JpqlSearch().and("a.accountId = :accountId", "accountId", accountId);
        if (filter.getEntityType() != null) {
            search.and("a.entityType = :entityType", "entityType", filter.getEntityType());
        }
        if (filter.getAction() != null) {
            search.and("a.action = :action", "action", filter.getAction());
        }
        if (filter.getPerformedById() != null) {
            search.and("a.performedById = :performedById", "performedById", filter.getPerformedById());
        }
        if (filter.getEntityId() != null) {
            search.and("a.entityId = :entityId", "entityId", filter.getEntityId());
        }
        String pattern = SearchUtils.containsPattern(filter.getSearch());
        if (pattern != null) {
            search.and("lower(a.performedBy)" + SearchUtils.LIKE, "search", pattern);
        }
        return search;
    }
}
