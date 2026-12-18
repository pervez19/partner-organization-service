package com.mycompany.partnerorganizationservice.repository;

import com.mycompany.partnerorganizationservice.entity.PartnerProjectEntity;
import com.mycompany.partnerorganizationservice.filter.AssignmentFilter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;

public interface PartnerProjectRepositoryCustom {

    Page<PartnerProjectEntity> search(String accountId, AssignmentFilter filter, Pageable pageable);

    List<PartnerProjectEntity> search(String accountId, AssignmentFilter filter, Sort sort);
}
