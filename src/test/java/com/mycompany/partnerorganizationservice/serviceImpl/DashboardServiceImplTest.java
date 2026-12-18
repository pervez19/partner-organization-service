package com.mycompany.partnerorganizationservice.serviceImpl;

import com.mycompany.partnerorganizationservice.dto.DashboardDTOs.LabelCount;
import com.mycompany.partnerorganizationservice.dto.DashboardDTOs.Overview;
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

        Overview overview = service.overview("ACC-1");

        assertThat(overview.totalPartners()).isEqualTo(9);
        assertThat(overview.activePartners()).isEqualTo(7);
        assertThat(overview.suspendedPartners()).isZero();
        assertThat(overview.totalProjects()).isEqualTo(5);
        assertThat(overview.ongoingProjects()).isEqualTo(4);
        assertThat(overview.plannedProjects()).isZero();
    }

    @Test
    void projectStatisticsListEveryStatusInOrder() {
        when(projects.countByStatus("ACC-1")).thenReturn(List.of(projectCount(ProjectStatus.CANCELLED, 3)));

        List<LabelCount> byStatus = service.projectStatistics("ACC-1").byStatus();

        assertThat(byStatus).extracting(LabelCount::label)
                .containsExactly("PLANNED", "ONGOING", "COMPLETED", "ON_HOLD", "CANCELLED");
        assertThat(byStatus.get(4).count()).isEqualTo(3);
        assertThat(byStatus.get(0).count()).isZero();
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
