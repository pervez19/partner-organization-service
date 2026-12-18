package com.mycompany.partnerorganizationservice.repository;

import com.mycompany.partnerorganizationservice.entity.ProjectEntity;
import com.mycompany.partnerorganizationservice.filter.ProjectFilter;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;

public class ProjectRepositoryCustomImpl implements ProjectRepositoryCustom {

    @PersistenceContext
    private final EntityManager entityManager;

    public ProjectRepositoryCustomImpl(EntityManager entityManager) {
        this.entityManager = entityManager;
    }

    @Override
    public Page<ProjectEntity> search(String accountId, ProjectFilter filter, Pageable pageable) {
        return where(accountId, filter).page(entityManager, "select p from ProjectEntity p",
                "select count(p) from ProjectEntity p", "p", ProjectEntity.class, pageable);
    }

    @Override
    public List<ProjectEntity> search(String accountId, ProjectFilter filter, Sort sort) {
        return where(accountId, filter).list(entityManager, "select p from ProjectEntity p", "p", ProjectEntity.class, sort);
    }

    private static JpqlSearch where(String accountId, ProjectFilter filter) {
        // always: only this account, never deleted projects
        JpqlSearch search = new JpqlSearch()
                .and("p.accountId = :accountId", "accountId", accountId)
                .and("p.isDeleted = false");
        if (filter.getStatus() != null) {
            search.and("p.status = :status", "status", filter.getStatus());
        }
        if (filter.getStartDateFrom() != null) {
            search.and("p.startDate >= :startDateFrom", "startDateFrom", filter.getStartDateFrom());
        }
        if (filter.getStartDateTo() != null) {
            search.and("p.startDate <= :startDateTo", "startDateTo", filter.getStartDateTo());
        }
        // projects this partner is actively assigned to (uses the partner_projects (project_id, status) index)
        if (filter.getPartnerId() != null) {
            search.and("exists (select 1 from PartnerProjectEntity pp where pp.project.id = p.id"
                            + " and pp.partner.id = :partnerId"
                            + " and pp.status = com.mycompany.partnerorganizationservice.enums.AssignmentStatus.ACTIVE)",
                    "partnerId", filter.getPartnerId());
        }
        String pattern = SearchUtils.containsPattern(filter.getSearch());
        if (pattern != null) {
            search.and("(lower(p.projectName)" + SearchUtils.LIKE
                    + " or lower(p.projectCode)" + SearchUtils.LIKE + ")", "search", pattern);
        }
        return search;
    }
}
