package com.mycompany.partnerorganizationservice.serviceImpl;

import com.mycompany.partnerorganizationservice.dto.ListFilters.ProjectFilter;
import com.mycompany.partnerorganizationservice.dto.PageQuery;
import com.mycompany.partnerorganizationservice.entity.ProjectEntity;
import com.mycompany.partnerorganizationservice.enums.AuditAction;
import com.mycompany.partnerorganizationservice.enums.AuditEntityType;
import com.mycompany.partnerorganizationservice.enums.ProjectStatus;
import com.mycompany.partnerorganizationservice.exception.BadRequestException;
import com.mycompany.partnerorganizationservice.exception.DuplicateException;
import com.mycompany.partnerorganizationservice.repository.PartnerProjectRepository;
import com.mycompany.partnerorganizationservice.repository.ProjectRepository;
import com.mycompany.partnerorganizationservice.service.AuditLogService;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static com.mycompany.partnerorganizationservice.TestData.ALICE;
import static com.mycompany.partnerorganizationservice.TestData.project;
import static com.mycompany.partnerorganizationservice.TestData.projectRequest;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ProjectServiceImplTest {

    private static final LocalDate JAN_1 = LocalDate.of(2026, 1, 1);
    private static final LocalDate DEC_31 = LocalDate.of(2026, 12, 31);

    private final ProjectRepository projects = mock(ProjectRepository.class);
    private final PartnerProjectRepository assignments = mock(PartnerProjectRepository.class);
    private final AuditLogService audit = mock(AuditLogService.class);
    private final ProjectServiceImpl service = new ProjectServiceImpl(projects, assignments, audit);

    @Test
    void createSavesTheProjectInTheUsersAccount() {
        when(projects.save(any())).thenAnswer(call -> {
            ProjectEntity saved = call.getArgument(0);
            saved.setId(5L);
            return saved;
        });

        service.create(ALICE, projectRequest("WATER-1", JAN_1, DEC_31));

        verify(projects).save(org.mockito.ArgumentMatchers.argThat(p -> "ACC-1".equals(p.getAccountId())));
        verify(audit).record(eq(ALICE), eq(AuditEntityType.PROJECT), eq(5L), eq(AuditAction.CREATE), isNull(), any());
    }

    @Test
    void endDateBeforeStartDateIsRejected() {
        assertThatThrownBy(() -> service.create(ALICE, projectRequest("WATER-1", DEC_31, JAN_1)))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("End date");
        assertThatThrownBy(() -> service.update(ALICE, 1L, projectRequest("WATER-1", DEC_31, JAN_1)))
                .isInstanceOf(BadRequestException.class);
        verify(projects, never()).save(any());
    }

    @Test
    void sameStartAndEndDateIsAllowed() {
        when(projects.save(any())).thenAnswer(call -> call.getArgument(0));

        service.create(ALICE, projectRequest("ONE-DAY", JAN_1, JAN_1));

        verify(projects).save(any());
    }

    @Test
    void createRejectsACodeAlreadyUsedInTheAccount() {
        when(projects.existsByAccountIdAndProjectCodeIgnoreCaseAndIsDeletedFalse("ACC-1", "WATER-1")).thenReturn(true);

        assertThatThrownBy(() -> service.create(ALICE, projectRequest("WATER-1", JAN_1, null)))
                .isInstanceOf(DuplicateException.class);
    }

    @Test
    void listRejectsAnUpsideDownDateRange() {
        ProjectFilter filter = new ProjectFilter();
        filter.setStartDateFrom(DEC_31);
        filter.setStartDateTo(JAN_1);

        assertThatThrownBy(() -> service.findAll("ACC-1", filter, new PageQuery())).isInstanceOf(BadRequestException.class);
    }

    @Test
    void deleteOnlyMarksTheProject() {
        ProjectEntity stored = project(1L, ProjectStatus.ONGOING);
        when(projects.findByIdAndAccountIdAndIsDeletedFalse(1L, "ACC-1")).thenReturn(Optional.of(stored));

        service.delete(ALICE, 1L);

        assertThat(stored.getIsDeleted()).isTrue();
        verify(projects, never()).delete(any(ProjectEntity.class));
    }
}
