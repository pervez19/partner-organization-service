package com.mycompany.partnerorganizationservice.serviceImpl;

import com.mycompany.partnerorganizationservice.dto.DashboardDTOs.LabelCount;
import com.mycompany.partnerorganizationservice.dto.DashboardDTOs.Overview;
import com.mycompany.partnerorganizationservice.dto.DashboardDTOs.PartnerCount;
import com.mycompany.partnerorganizationservice.dto.DashboardDTOs.ProjectStatistics;
import com.mycompany.partnerorganizationservice.dto.DashboardDTOs.Recent;
import com.mycompany.partnerorganizationservice.enums.AssignmentStatus;
import com.mycompany.partnerorganizationservice.enums.PartnerStatus;
import com.mycompany.partnerorganizationservice.enums.ProjectStatus;
import com.mycompany.partnerorganizationservice.mapper.PartnerMapper;
import com.mycompany.partnerorganizationservice.mapper.ProjectMapper;
import com.mycompany.partnerorganizationservice.repository.PartnerProjectRepository;
import com.mycompany.partnerorganizationservice.repository.PartnerRepository;
import com.mycompany.partnerorganizationservice.repository.ProjectRepository;
import com.mycompany.partnerorganizationservice.service.DashboardService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Arrays;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private static final int TOP_PARTNERS = 10;

    private final PartnerRepository partnerRepository;
    private final ProjectRepository projectRepository;
    private final PartnerProjectRepository partnerProjectRepository;

    @Override
    public Overview overview(String accountId) {
        Map<PartnerStatus, Long> partners = partnerCountsByStatus(accountId);
        Map<ProjectStatus, Long> projects = projectCountsByStatus(accountId);

        return new Overview(
                sum(partners),
                partners.get(PartnerStatus.ACTIVE),
                partners.get(PartnerStatus.INACTIVE),
                partners.get(PartnerStatus.SUSPENDED),
                sum(projects),
                projects.get(ProjectStatus.PLANNED),
                projects.get(ProjectStatus.ONGOING),
                projects.get(ProjectStatus.COMPLETED),
                projects.get(ProjectStatus.ON_HOLD),
                projects.get(ProjectStatus.CANCELLED));
    }

    @Override
    public ProjectStatistics projectStatistics(String accountId) {
        Map<ProjectStatus, Long> projects = projectCountsByStatus(accountId);
        List<LabelCount> byStatus = Arrays.stream(ProjectStatus.values())
                .map(status -> new LabelCount(status.name(), projects.get(status)))
                .toList();

        List<PartnerCount> byPartner = partnerProjectRepository
                .countProjectsPerPartner(accountId, AssignmentStatus.ACTIVE, PageRequest.of(0, TOP_PARTNERS))
                .stream()
                .map(row -> new PartnerCount(row.getPartnerId(), row.getPartnerName(), row.getTotal()))
                .toList();

        return new ProjectStatistics(byStatus, byPartner);
    }

    @Override
    public Recent recent(String accountId) {
        return new Recent(
                partnerRepository.findTop5ByAccountIdAndIsDeletedFalseOrderByCreatedAtDesc(accountId)
                        .stream().map(PartnerMapper::toDto).toList(),
                projectRepository.findTop5ByAccountIdAndIsDeletedFalseOrderByCreatedAtDesc(accountId)
                        .stream().map(ProjectMapper::toDto).toList());
    }

    /** Every status is present in the map; statuses without rows count 0. */
    private Map<PartnerStatus, Long> partnerCountsByStatus(String accountId) {
        Map<PartnerStatus, Long> counts = new EnumMap<>(PartnerStatus.class);
        for (PartnerStatus status : PartnerStatus.values()) {
            counts.put(status, 0L);
        }
        partnerRepository.countByStatus(accountId).forEach(row -> counts.put(row.getStatus(), row.getTotal()));
        return counts;
    }

    /** Every status is present in the map; statuses without rows count 0. */
    private Map<ProjectStatus, Long> projectCountsByStatus(String accountId) {
        Map<ProjectStatus, Long> counts = new EnumMap<>(ProjectStatus.class);
        for (ProjectStatus status : ProjectStatus.values()) {
            counts.put(status, 0L);
        }
        projectRepository.countByStatus(accountId).forEach(row -> counts.put(row.getStatus(), row.getTotal()));
        return counts;
    }

    private static long sum(Map<?, Long> counts) {
        return counts.values().stream().mapToLong(Long::longValue).sum();
    }
}
