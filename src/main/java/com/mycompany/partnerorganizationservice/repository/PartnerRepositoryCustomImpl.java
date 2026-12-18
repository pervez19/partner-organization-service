package com.mycompany.partnerorganizationservice.repository;

import com.mycompany.partnerorganizationservice.entity.PartnerEntity;
import com.mycompany.partnerorganizationservice.filter.PartnerFilter;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;

public class PartnerRepositoryCustomImpl implements PartnerRepositoryCustom {

    @PersistenceContext
    private final EntityManager entityManager;

    public PartnerRepositoryCustomImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public Page<PartnerEntity> search(String accountId, PartnerFilter filter, Pageable pageable) {
        return where(accountId, filter).page(entityManager, "select p from PartnerEntity p",
                "select count(p) from PartnerEntity p", "p", PartnerEntity.class, pageable);
    }

    @Override
    public List<PartnerEntity> search(String accountId, PartnerFilter filter, Sort sort) {
        return where(accountId, filter).list(entityManager, "select p from PartnerEntity p", "p", PartnerEntity.class, sort);
    }

    private static JpqlSearch where(String accountId, PartnerFilter filter) {
        // always: only this account, never deleted partners
        JpqlSearch search = new JpqlSearch()
                .and("p.accountId = :accountId", "accountId", accountId)
                .and("p.isDeleted = false");
        if (filter.getStatus() != null) {
            search.and("p.status = :status", "status", filter.getStatus());
        }
        if (filter.getOrganizationType() != null) {
            search.and("p.organizationType = :organizationType", "organizationType", filter.getOrganizationType());
        }
        String pattern = SearchUtils.containsPattern(filter.getSearch());
        if (pattern != null) {
            search.and("(lower(p.organizationName)" + SearchUtils.LIKE
                    + " or lower(p.organizationCode)" + SearchUtils.LIKE
                    + " or lower(p.email)" + SearchUtils.LIKE
                    + " or lower(p.contactPerson)" + SearchUtils.LIKE + ")", "search", pattern);
        }
        return search;
    }
}
