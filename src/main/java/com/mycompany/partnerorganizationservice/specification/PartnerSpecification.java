package com.mycompany.partnerorganizationservice.specification;

import com.mycompany.partnerorganizationservice.dto.ListFilters.PartnerFilter;
import com.mycompany.partnerorganizationservice.entity.PartnerEntity;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

import static com.mycompany.partnerorganizationservice.specification.SearchUtils.contains;

/** Builds the WHERE clause of the partner list from the filters the user filled in. */
public final class PartnerSpecification {

    public static Specification<PartnerEntity> build(String accountId, PartnerFilter filter) {
        return (root, query, cb) -> {
            List<Predicate> where = new ArrayList<>();

            // always: only this account, never deleted partners
            where.add(cb.equal(root.get("accountId"), accountId));
            where.add(cb.isFalse(root.get("isDeleted")));

            if (filter.getStatus() != null) {
                where.add(cb.equal(root.get("status"), filter.getStatus()));
            }
            if (filter.getOrganizationType() != null) {
                where.add(cb.equal(root.get("organizationType"), filter.getOrganizationType()));
            }

            String pattern = SearchUtils.containsPattern(filter.getSearch());
            if (pattern != null) {
                where.add(cb.or(
                        contains(cb, root.get("organizationName"), pattern),
                        contains(cb, root.get("organizationCode"), pattern),
                        contains(cb, root.get("email"), pattern),
                        contains(cb, root.get("contactPerson"), pattern)));
            }

            return cb.and(where.toArray(new Predicate[0]));
        };
    }
}
