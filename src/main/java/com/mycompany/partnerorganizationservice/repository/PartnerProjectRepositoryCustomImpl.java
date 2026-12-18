package com.mycompany.partnerorganizationservice.repository;

import com.mycompany.partnerorganizationservice.entity.PartnerProjectEntity;
import com.mycompany.partnerorganizationservice.filter.AssignmentFilter;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;

public class PartnerProjectRepositoryCustomImpl implements PartnerProjectRepositoryCustom {

    @PersistenceContext
    private final EntityManager entityManager;

    public PartnerProjectRepositoryCustomImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    // One explicit join per side, reused by the fetch and the search, so partner/project are joined once
    // (Specification + @EntityGraph joined each table twice).
    private static final String SELECT = "select pp from PartnerProjectEntity pp join fetch pp.partner p join fetch pp.project pr";

    @Override
    public Page<PartnerProjectEntity> search(String accountId, AssignmentFilter filter, Pageable pageable) {
        // the count only needs the joins when the search text filters on partner/project columns
        String count = "select count(pp) from PartnerProjectEntity pp"
                + (SearchUtils.containsPattern(filter.getSearch()) != null ? " join pp.partner p join pp.project pr" : "");
        return where(accountId, filter).page(entityManager, SELECT, count, "pp", PartnerProjectEntity.class, pageable);
    }

    @Override
    public List<PartnerProjectEntity> search(String accountId, AssignmentFilter filter, Sort sort) {
        return where(accountId, filter).list(entityManager, SELECT, "pp", PartnerProjectEntity.class, sort);
    }

    private static JpqlSearch where(String accountId, AssignmentFilter filter) {
        // always: only this account
        JpqlSearch search = new JpqlSearch().and("pp.accountId = :accountId", "accountId", accountId);
        if (filter.getStatus() != null) {
            search.and("pp.status = :status", "status", filter.getStatus());
        }
        // pp.partner.id / pp.project.id read the foreign key column, no join needed
        if (filter.getPartnerId() != null) {
            search.and("pp.partner.id = :partnerId", "partnerId", filter.getPartnerId());
        }
        if (filter.getProjectId() != null) {
            search.and("pp.project.id = :projectId", "projectId", filter.getProjectId());
        }
        if (filter.getRelationshipType() != null) {
            search.and("pp.relationshipType = :relationshipType", "relationshipType", filter.getRelationshipType());
        }
        String pattern = SearchUtils.containsPattern(filter.getSearch());
        if (pattern != null) {
            search.and("(lower(p.organizationName)" + SearchUtils.LIKE
                    + " or lower(p.organizationCode)" + SearchUtils.LIKE
                    + " or lower(pr.projectName)" + SearchUtils.LIKE
                    + " or lower(pr.projectCode)" + SearchUtils.LIKE + ")", "search", pattern);
        }
        return search;
    }
}
