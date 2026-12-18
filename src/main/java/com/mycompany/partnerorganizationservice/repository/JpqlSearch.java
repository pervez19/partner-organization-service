package com.mycompany.partnerorganizationservice.repository;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.support.PageableExecutionUtils;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Pattern;

/** The WHERE clause, sort and paging shared by the list queries of the custom repositories. */
final class JpqlSearch {

    private static final Pattern FIELD = Pattern.compile("[A-Za-z]+");

    private final List<String> conditions = new ArrayList<>();
    private final Map<String, Object> params = new HashMap<>();

    JpqlSearch and(String condition) {
        conditions.add(condition);
        return this;
    }

    JpqlSearch and(String condition, String param, Object value) {
        params.put(param, value);
        return and(condition);
    }

    String where() {
        return conditions.isEmpty() ? "" : " where " + String.join(" and ", conditions);
    }

    <E> List<E> list(EntityManager em, String select, String alias, Class<E> type, Sort sort) {
        return bind(em.createQuery(select + where() + orderBy(alias, sort), type)).getResultList();
    }

    /** Runs the count query only when the total cannot be known from the page itself (e.g. a last, partial page). */
    <E> Page<E> page(EntityManager em, String select, String count, String alias, Class<E> type, Pageable pageable) {
        List<E> content = bind(em.createQuery(select + where() + orderBy(alias, pageable.getSort()), type))
                .setFirstResult((int) pageable.getOffset())
                .setMaxResults(pageable.getPageSize())
                .getResultList();
        return PageableExecutionUtils.getPage(content, pageable,
                () -> bind(em.createQuery(count + where(), Long.class)).getSingleResult());
    }

    private <R> TypedQuery<R> bind(TypedQuery<R> query) {
        params.forEach(query::setParameter);
        return query;
    }

    // Sort fields are whitelisted by Pagination.toSort; the check here keeps anything else out of the JPQL text.
    private static String orderBy(String alias, Sort sort) {
        List<String> parts = new ArrayList<>();
        for (Sort.Order order : sort) {
            if (!FIELD.matcher(order.getProperty()).matches()) {
                throw new IllegalArgumentException("Invalid sort field: " + order.getProperty());
            }
            parts.add(alias + "." + order.getProperty() + (order.isAscending() ? " asc" : " desc"));
        }
        return parts.isEmpty() ? "" : " order by " + String.join(", ", parts);
    }
}
