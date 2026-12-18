package com.mycompany.partnerorganizationservice.specification;

import jakarta.persistence.criteria.CriteriaBuilder;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;

public final class SearchUtils {

    private static final char ESCAPE = '\\';

    /**
     * "acme" -> "%acme%" for a case-insensitive "contains" search. Returns null for an empty search (= no filter).
     * % and _ typed by the user are escaped, so they are searched for literally instead of acting as wildcards.
     */
    public static String containsPattern(String search) {
        if (search == null || search.isBlank()) {
            return null;
        }
        String escaped = search.trim().toLowerCase()
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
        return "%" + escaped + "%";
    }

    /** lower(column) LIKE pattern */
    public static Predicate contains(CriteriaBuilder cb, Expression<String> column, String pattern) {
        return cb.like(cb.lower(column), pattern, ESCAPE);
    }
}
