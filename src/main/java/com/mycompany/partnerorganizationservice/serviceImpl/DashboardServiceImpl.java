package com.mycompany.partnerorganizationservice.serviceImpl;

import com.mycompany.partnerorganizationservice.dto.LabelCountDTO;
import com.mycompany.partnerorganizationservice.dto.OverviewDTO;
import com.mycompany.partnerorganizationservice.dto.PartnerCountDTO;
import com.mycompany.partnerorganizationservice.dto.ProjectStatisticsDTO;
import com.mycompany.partnerorganizationservice.dto.RecentDTO;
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
    public OverviewDTO overview(String accountId) {
        Map<PartnerStatus, Long> partners = partnerCountsByStatus(accountId);
        Map<ProjectStatus, Long> projects = projectCountsByStatus(accountId);

        return new OverviewDTO(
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
    public ProjectStatisticsDTO projectStatistics(String accountId) {
        Map<ProjectStatus, Long> projects = projectCountsByStatus(accountId);
        List<LabelCountDTO> byStatus = Arrays.stream(ProjectStatus.values())
                .map(status -> new LabelCountDTO(status.name(), projects.get(status)))
                .toList();

        List<PartnerCountDTO> byPartner = partnerProjectRepository
                .countProjectsPerPartner(accountId, AssignmentStatus.ACTIVE, PageRequest.of(0, TOP_PARTNERS))
                .stream()
                .map(row -> new PartnerCountDTO(row.getPartnerId(), row.getPartnerName(), row.getTotal()))
                .toList();

        return new ProjectStatisticsDTO(byStatus, byPartner);
    }

    @Override
    public RecentDTO recent(String accountId) {
        return new RecentDTO(
                partnerRepository.findTop5ByAccountIdAndIsDeletedFalseOrderByCreatedAtDesc(accountId)
                        .stream().map(PartnerMapper.entityToDto()::map).toList(),
                projectRepository.findTop5ByAccountIdAndIsDeletedFalseOrderByCreatedAtDesc(accountId)
                        .stream().map(ProjectMapper.entityToDto()::map).toList());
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
