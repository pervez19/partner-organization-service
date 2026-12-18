package com.mycompany.partnerorganizationservice.repository;

import com.mycompany.partnerorganizationservice.entity.ProjectEntity;
import com.mycompany.partnerorganizationservice.filter.ProjectFilter;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import java.util.List;

public interface ProjectRepositoryCustom {

    Page<ProjectEntity> search(String accountId, ProjectFilter filter, Pageable pageable);

    List<ProjectEntity> search(String accountId, ProjectFilter filter, Sort sort);
}
