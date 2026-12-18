package com.mycompany.partnerorganizationservice.filter;

import com.mycompany.partnerorganizationservice.enums.OrganizationType;
import com.mycompany.partnerorganizationservice.enums.PartnerStatus;
import lombok.Data;
import lombok.EqualsAndHashCode;

/** GET /api/v1/partners?search=&status=&organizationType= (+ paging). Empty field = no filter. */
@Data
@EqualsAndHashCode(callSuper = true)
public class PartnerFilter extends Pagination {
    private String search;
    private PartnerStatus status;
    private OrganizationType organizationType;
}
