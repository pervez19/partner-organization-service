package com.mycompany.partnerorganizationservice.dto;

import com.mycompany.partnerorganizationservice.enums.ProjectStatus;
import lombok.Data;
import lombok.experimental.Accessors;

import java.math.BigDecimal;
import java.time.LocalDate;

/** A project as sent to the client. */
@Data
@Accessors(chain = true)
public class ProjectDTO {
    private Long id;
    private String projectName;
    private String projectCode;
    private String description;
    private LocalDate startDate;
    private LocalDate endDate;
    private ProjectStatus status;
    private BigDecimal budget;
    private String fundingSource;
    private String location;
    private Long version;
    private String createdBy;
    private Long createdAt;
    private String updatedBy;
    private Long updatedAt;
}
