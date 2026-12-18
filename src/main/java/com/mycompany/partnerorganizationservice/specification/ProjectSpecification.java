package com.mycompany.partnerorganizationservice.specification;

import com.mycompany.partnerorganizationservice.dto.ListFilters.ProjectFilter;
import com.mycompany.partnerorganizationservice.entity.PartnerProjectEntity;
import com.mycompany.partnerorganizationservice.entity.ProjectEntity;
import com.mycompany.partnerorganizationservice.enums.AssignmentStatus;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

import static com.mycompany.partnerorganizationservice.specification.SearchUtils.contains;

/** Builds the WHERE clause of the project list from the filters the user filled in. */
public final class ProjectSpecification {

    public static Specification<ProjectEntity> build(String accountId, ProjectFilter filter) {
        return (root, query, cb) -> {
            List<Predicate> where = new ArrayList<>();

            // always: only this account, never deleted projects
            where.add(cb.equal(root.get("accountId"), accountId));
            where.add(cb.isFalse(root.get("isDeleted")));

            if (filter.getStatus() != null) {
                where.add(cb.equal(root.get("status"), filter.getStatus()));
            }
            if (filter.getStartDateFrom() != null) {
                where.add(cb.greaterThanOrEqualTo(root.get("startDate"), filter.getStartDateFrom()));
            }
            if (filter.getStartDateTo() != null) {
                where.add(cb.lessThanOrEqualTo(root.get("startDate"), filter.getStartDateTo()));
            }

            // projects this partner is actively assigned to:
            // EXISTS (select 1 from partner_projects where project = this project and partner = :partnerId and ACTIVE)
            if (filter.getPartnerId() != null) {
                Subquery<Long> assignment = query.subquery(Long.class);
                Root<PartnerProjectEntity> pp = assignment.from(PartnerProjectEntity.class);
                assignment.select(pp.get("id")).where(
                        cb.equal(pp.get("project"), root),
                        cb.equal(pp.get("partner").get("id"), filter.getPartnerId()),
                        cb.equal(pp.get("status"), AssignmentStatus.ACTIVE));
                where.add(cb.exists(assignment));
            }

            String pattern = SearchUtils.containsPattern(filter.getSearch());
            if (pattern != null) {
                where.add(cb.or(
                        contains(cb, root.get("projectName"), pattern),
                        contains(cb, root.get("projectCode"), pattern)));
            }

            return cb.and(where.toArray(new Predicate[0]));
        };
    }
}
