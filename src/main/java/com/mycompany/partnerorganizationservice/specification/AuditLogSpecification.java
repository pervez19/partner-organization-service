package com.mycompany.partnerorganizationservice.specification;

import com.mycompany.partnerorganizationservice.dto.ListFilters.AuditLogFilter;
import com.mycompany.partnerorganizationservice.entity.AuditLogEntity;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

import static com.mycompany.partnerorganizationservice.specification.SearchUtils.contains;

/** Builds the WHERE clause of the audit log list from the filters the user filled in. */
public final class AuditLogSpecification {

    public static Specification<AuditLogEntity> build(String accountId, AuditLogFilter filter) {
        return (root, query, cb) -> {
            List<Predicate> where = new ArrayList<>();

            // always: only this account
            where.add(cb.equal(root.get("accountId"), accountId));

            if (filter.getEntityType() != null) {
                where.add(cb.equal(root.get("entityType"), filter.getEntityType()));
            }
            if (filter.getAction() != null) {
                where.add(cb.equal(root.get("action"), filter.getAction()));
            }
            if (filter.getPerformedById() != null) {
                where.add(cb.equal(root.get("performedById"), filter.getPerformedById()));
            }
            if (filter.getEntityId() != null) {
                where.add(cb.equal(root.get("entityId"), filter.getEntityId()));
            }

            String pattern = SearchUtils.containsPattern(filter.getSearch());
            if (pattern != null) {
                where.add(contains(cb, root.get("performedBy"), pattern));
            }

            return cb.and(where.toArray(new Predicate[0]));
        };
    }
}
