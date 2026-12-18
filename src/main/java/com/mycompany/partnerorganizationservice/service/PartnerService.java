package com.mycompany.partnerorganizationservice.service;

import com.mycompany.partnerorganizationservice.dto.ListFilters.PartnerFilter;
import com.mycompany.partnerorganizationservice.dto.PageQuery;
import com.mycompany.partnerorganizationservice.dto.PageResponse;
import com.mycompany.partnerorganizationservice.dto.PartnerDTO;
import com.mycompany.partnerorganizationservice.dto.PartnerRequest;
import com.mycompany.partnerorganizationservice.entity.PartnerEntity;
import com.mycompany.partnerorganizationservice.security.CurrentUser;

public interface PartnerService {

    PartnerDTO create(CurrentUser user, PartnerRequest request);

    PartnerDTO update(CurrentUser user, Long id, PartnerRequest request);

    PartnerDTO findById(String accountId, Long id);

    PageResponse<PartnerDTO> findAll(String accountId, PartnerFilter filter, PageQuery pageQuery);

    /** Soft delete; the partner's active project assignments are removed too. */
    void delete(CurrentUser user, Long id);

    /** For other services: the partner of this account, or DataNotFoundException. */
    PartnerEntity getPartnerInAccount(String accountId, Long id);
}
