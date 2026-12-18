package com.mycompany.partnerorganizationservice.repository;

import com.mycompany.partnerorganizationservice.entity.PartnerEntity;
import com.mycompany.partnerorganizationservice.filter.PartnerFilter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;

public interface PartnerRepositoryCustom {

    Page<PartnerEntity> search(String accountId, PartnerFilter filter, Pageable pageable);

    List<PartnerEntity> search(String accountId, PartnerFilter filter, Sort sort);
}
