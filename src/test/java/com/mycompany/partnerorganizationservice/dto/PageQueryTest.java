package com.mycompany.partnerorganizationservice.dto;

import com.mycompany.partnerorganizationservice.specification.SearchUtils;
import org.junit.jupiter.api.Test;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class PageQueryTest {

    private static final Set<String> ALLOWED = Set.of("organizationName", "createdAt");

    @Test
    void sortsOnAnAllowedFieldInTheRequestedDirection() {
        PageQuery query = new PageQuery();
        query.setSortBy("organizationName");
        query.setSortDirection("asc");

        Sort.Order order = query.toPageable(ALLOWED, "createdAt").getSort().getOrderFor("organizationName");

        assertThat(order).isNotNull();
        assertThat(order.getDirection()).isEqualTo(Sort.Direction.ASC);
    }

    @Test
    void unknownSortFieldFallsBackToTheDefault() {
        PageQuery query = new PageQuery();
        query.setSortBy("accountId"); // not allowed: must not be sortable

        Pageable pageable = query.toPageable(ALLOWED, "createdAt");

        assertThat(pageable.getSort().getOrderFor("accountId")).isNull();
        assertThat(pageable.getSort().getOrderFor("createdAt")).isNotNull();
    }

    @Test
    void pageSizeIsKeptBetween1And100() {
        PageQuery query = new PageQuery();
        query.setSize(5000);
        query.setPage(-3);

        Pageable pageable = query.toPageable(ALLOWED, "createdAt");

        assertThat(pageable.getPageSize()).isEqualTo(100);
        assertThat(pageable.getPageNumber()).isZero();
    }

    @Test
    void searchWildcardsTypedByTheUserAreSearchedLiterally() {
        assertThat(SearchUtils.containsPattern("  50%_Off ")).isEqualTo("%50\\%\\_off%");
        assertThat(SearchUtils.containsPattern("   ")).isNull();
        assertThat(SearchUtils.containsPattern(null)).isNull();
    }
}
