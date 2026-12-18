package com.mycompany.partnerorganizationservice.serviceImpl;

import com.mycompany.partnerorganizationservice.dto.LabelCountDTO;
import com.mycompany.partnerorganizationservice.dto.OverviewDTO;
import com.mycompany.partnerorganizationservice.enums.PartnerStatus;
import com.mycompany.partnerorganizationservice.enums.ProjectStatus;
import com.mycompany.partnerorganizationservice.repository.PartnerProjectRepository;
import com.mycompany.partnerorganizationservice.repository.PartnerRepository;
import com.mycompany.partnerorganizationservice.repository.ProjectRepository;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class DashboardServiceImplTest {

    private final PartnerRepository partners = mock(PartnerRepository.class);
    private final ProjectRepository projects = mock(ProjectRepository.class);
    private final PartnerProjectRepository assignments = mock(PartnerProjectRepository.class);
    private final DashboardServiceImpl service = new DashboardServiceImpl(partners, projects, assignments);

    @Test
    void overviewAddsUpTheDatabaseCountsAndShowsZeroForMissingStatuses() {
        when(partners.countByStatus("ACC-1")).thenReturn(List.of(partnerCount(PartnerStatus.ACTIVE, 7), partnerCount(PartnerStatus.INACTIVE, 2)));
        when(projects.countByStatus("ACC-1")).thenReturn(List.of(projectCount(ProjectStatus.ONGOING, 4), projectCount(ProjectStatus.COMPLETED, 1)));

        OverviewDTO overview = service.overview("ACC-1");

        assertThat(overview.getTotalPartners()).isEqualTo(9);
        assertThat(overview.getActivePartners()).isEqualTo(7);
        assertThat(overview.getSuspendedPartners()).isZero();
        assertThat(overview.getTotalProjects()).isEqualTo(5);
        assertThat(overview.getOngoingProjects()).isEqualTo(4);
        assertThat(overview.getPlannedProjects()).isZero();
    }

    @Test
    void projectStatisticsListEveryStatusInOrder() {
        when(projects.countByStatus("ACC-1")).thenReturn(List.of(projectCount(ProjectStatus.CANCELLED, 3)));

        List<LabelCountDTO> byStatus = service.projectStatistics("ACC-1").getByStatus();

        assertThat(byStatus).extracting(LabelCountDTO::getLabel)
                .containsExactly("PLANNED", "ONGOING", "COMPLETED", "ON_HOLD", "CANCELLED");
        assertThat(byStatus.get(4).getCount()).isEqualTo(3);
        assertThat(byStatus.get(0).getCount()).isZero();
    }

    private static PartnerRepository.StatusCount partnerCount(PartnerStatus status, long total) {
        return new PartnerRepository.StatusCount() {
            public PartnerStatus getStatus() { return status; }
            public Long getTotal() { return total; }
        };
    }

    private static ProjectRepository.StatusCount projectCount(ProjectStatus status, long total) {
        return new ProjectRepository.StatusCount() {
            public ProjectStatus getStatus() { return status; }
            public Long getTotal() { return total; }
        };
    }
}
