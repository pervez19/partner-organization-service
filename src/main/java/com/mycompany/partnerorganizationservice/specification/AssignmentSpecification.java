package com.mycompany.partnerorganizationservice.specification;

import com.mycompany.partnerorganizationservice.dto.ListFilters.AssignmentFilter;
import com.mycompany.partnerorganizationservice.entity.PartnerProjectEntity;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

import static com.mycompany.partnerorganizationservice.specification.SearchUtils.contains;

/** Builds the WHERE clause of the assignment lists from the filters the user filled in. */
public final class AssignmentSpecification {

    public static Specification<PartnerProjectEntity> build(String accountId, AssignmentFilter filter) {
        return (root, query, cb) -> {
            List<Predicate> where = new ArrayList<>();

            // always: only this account
            where.add(cb.equal(root.get("accountId"), accountId));

            if (filter.getStatus() != null) {
                where.add(cb.equal(root.get("status"), filter.getStatus()));
            }
            if (filter.getPartnerId() != null) {
                where.add(cb.equal(root.get("partner").get("id"), filter.getPartnerId()));
            }
            if (filter.getProjectId() != null) {
                where.add(cb.equal(root.get("project").get("id"), filter.getProjectId()));
            }
            if (filter.getRelationshipType() != null) {
                where.add(cb.equal(root.get("relationshipType"), filter.getRelationshipType()));
            }

            String pattern = SearchUtils.containsPattern(filter.getSearch());
            if (pattern != null) {
                where.add(cb.or(
                        contains(cb, root.get("partner").get("organizationName"), pattern),
                        contains(cb, root.get("partner").get("organizationCode"), pattern),
                        contains(cb, root.get("project").get("projectName"), pattern),
                        contains(cb, root.get("project").get("projectCode"), pattern)));
            }

            return cb.and(where.toArray(new Predicate[0]));
        };
    }
}
