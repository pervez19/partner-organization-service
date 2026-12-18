package com.mycompany.partnerorganizationservice.filter;

import com.mycompany.partnerorganizationservice.enums.ProjectStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;

/** GET /api/v1/projects?search=&status=&startDateFrom=&startDateTo=&partnerId= (+ paging). Empty field = no filter. */
@Data
@EqualsAndHashCode(callSuper = true)
public class ProjectFilter extends Pagination {
    private String search;
    private ProjectStatus status;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDateFrom;
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate startDateTo;
    private Long partnerId;
}
