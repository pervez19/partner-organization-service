package com.mycompany.partnerorganizationservice.dto;

import lombok.Data;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Set;

/**
 * Paging and sorting query parameters shared by every list endpoint:
 * {@code ?page=0&size=10&sortBy=createdAt&sortDirection=DESC}
 */
@Data
public class PageQuery {

    private static final int MAX_PAGE_SIZE = 100;

    private Integer page = 0;
    private Integer size = 10;
    private String sortBy;
    private String sortDirection = "DESC";

    /**
     * Builds the Pageable. Only the fields in {@code allowedSortFields} may be sorted on; anything else falls back to
     * {@code defaultSortField}, so a client cannot sort on (and probe) columns we did not choose to expose.
     */
    public Pageable toPageable(Set<String> allowedSortFields, String defaultSortField) {
        int safePage = page == null || page < 0 ? 0 : page;
        int safeSize = size == null || size < 1 ? 10 : Math.min(size, MAX_PAGE_SIZE);
        String field = sortBy != null && allowedSortFields.contains(sortBy) ? sortBy : defaultSortField;
        Sort.Direction direction = "ASC".equalsIgnoreCase(sortDirection) ? Sort.Direction.ASC : Sort.Direction.DESC;
        // id as a tie-breaker keeps the order stable between pages when many rows share the same value
        return PageRequest.of(safePage, safeSize, Sort.by(direction, field).and(Sort.by(direction, "id")));
    }
}
