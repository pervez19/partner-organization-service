package com.mycompany.partnerorganizationservice.dto;

import com.mycompany.partnerorganizationservice.enums.ProjectStatus;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Body of POST and PUT /api/v1/projects. "End date not before start date" is checked in ProjectServiceImpl. */
@Data
public class ProjectRequest {

    /** The signed-in user's account. @PreAuthorize rejects (403) any other value. */
    @NotBlank(message = "Account id is required")
    private String accountId;

    @NotBlank(message = "Project name is required")
    @Size(max = 150, message = "Project name must be at most 150 characters")
    private String projectName;

    @NotBlank(message = "Project code is required")
    @Size(max = 50, message = "Project code must be at most 50 characters")
    @Pattern(regexp = "^[A-Za-z0-9_-]+$", message = "Project code may only contain letters, digits, - and _")
    private String projectCode;

    @NotNull(message = "Status is required")
    private ProjectStatus status;

    @NotNull(message = "Start date is required")
    private LocalDate startDate;

    private LocalDate endDate;

    @DecimalMin(value = "0", message = "Budget cannot be negative")
    @Digits(integer = 17, fraction = 2, message = "Budget is too large or has more than 2 decimals")
    private BigDecimal budget;

    @Size(max = 150, message = "Funding source must be at most 150 characters")
    private String fundingSource;

    @Size(max = 255, message = "Location must be at most 255 characters")
    private String location;

    @Size(max = 1000, message = "Description must be at most 1000 characters")
    private String description;

    /** Update only: the version the client loaded. */
    private Long version;
}
