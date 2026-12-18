package com.mycompany.partnerorganizationservice.serviceImpl;

import com.mycompany.partnerorganizationservice.dto.AssignmentDTO;
import com.mycompany.partnerorganizationservice.dto.PagedResult;
import com.mycompany.partnerorganizationservice.dto.AssignmentRequest;
import com.mycompany.partnerorganizationservice.filter.AssignmentFilter;
import com.mycompany.partnerorganizationservice.entity.PartnerProjectEntity;
import com.mycompany.partnerorganizationservice.enums.AssignmentStatus;
import com.mycompany.partnerorganizationservice.enums.AuditAction;
import com.mycompany.partnerorganizationservice.enums.AuditEntityType;
import com.mycompany.partnerorganizationservice.enums.PartnerStatus;
import com.mycompany.partnerorganizationservice.enums.ProjectStatus;
import com.mycompany.partnerorganizationservice.enums.RelationshipType;
import com.mycompany.partnerorganizationservice.exception.BadRequestException;
import com.mycompany.partnerorganizationservice.exception.DataNotFoundException;
import com.mycompany.partnerorganizationservice.exception.DuplicateException;
import com.mycompany.partnerorganizationservice.repository.PartnerProjectRepository;
import com.mycompany.partnerorganizationservice.service.AuditLogService;
import com.mycompany.partnerorganizationservice.service.PartnerService;
import com.mycompany.partnerorganizationservice.service.ProjectService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static com.mycompany.partnerorganizationservice.TestData.ALICE;
import static com.mycompany.partnerorganizationservice.TestData.partner;
import static com.mycompany.partnerorganizationservice.TestData.project;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PartnerProjectServiceImplTest {

    private final PartnerProjectRepository assignments = mock(PartnerProjectRepository.class);
    private final PartnerService partnerService = mock(PartnerService.class);
    private final ProjectService projectService = mock(ProjectService.class);
    private final AuditLogService audit = mock(AuditLogService.class);
    private final PartnerProjectServiceImpl service =
            new PartnerProjectServiceImpl(assignments, partnerService, projectService, audit);

    @Test
    void assignCreatesAnActiveAssignmentDatedTodayWhenNoDateIsGiven() {
        givenPartnerAndProject(PartnerStatus.ACTIVE, ProjectStatus.ONGOING);
        when(assignments.save(any())).thenAnswer(call -> {
            PartnerProjectEntity saved = call.getArgument(0);
            saved.setId(99L);
            return saved;
        });

        service.assign(ALICE, request(RelationshipType.LEAD_PARTNER));

        ArgumentCaptor<PartnerProjectEntity> saved = ArgumentCaptor.forClass(PartnerProjectEntity.class);
        verify(assignments).save(saved.capture());
        assertThat(saved.getValue().getAccountId()).isEqualTo("ACC-1");
        assertThat(saved.getValue().getStatus()).isEqualTo(AssignmentStatus.ACTIVE);
        assertThat(saved.getValue().getAssignedDate()).isEqualTo(LocalDate.now());
        verify(audit).record(eq(ALICE), eq(AuditEntityType.PARTNER_PROJECT), eq(99L), eq(AuditAction.ASSIGN), isNull(), any());
    }

    @Test
    void projectOfAnotherAccountCannotBeUsed() {
        when(partnerService.getPartnerInAccount("ACC-1", 1L)).thenReturn(partner(1L, PartnerStatus.ACTIVE));
        when(projectService.getProjectInAccount("ACC-1", 2L)).thenThrow(new DataNotFoundException("Project not found: 2"));

        assertThatThrownBy(() -> service.assign(ALICE, request(RelationshipType.LEAD_PARTNER)))
                .isInstanceOf(DataNotFoundException.class);
        verify(assignments, never()).save(any());
    }

    @Test
    void theSamePairCannotBeActiveTwice() {
        givenPartnerAndProject(PartnerStatus.ACTIVE, ProjectStatus.ONGOING);
        when(assignments.existsByAccountIdAndPartner_IdAndProject_IdAndStatus("ACC-1", 1L, 2L, AssignmentStatus.ACTIVE))
                .thenReturn(true);

        assertThatThrownBy(() -> service.assign(ALICE, request(RelationshipType.FUNDING_PARTNER)))
                .isInstanceOf(DuplicateException.class);
    }

    @Test
    void suspendedPartnersAndCancelledProjectsCannotBeAssigned() {
        givenPartnerAndProject(PartnerStatus.SUSPENDED, ProjectStatus.ONGOING);
        assertThatThrownBy(() -> service.assign(ALICE, request(RelationshipType.LEAD_PARTNER)))
                .isInstanceOf(BadRequestException.class);

        givenPartnerAndProject(PartnerStatus.ACTIVE, ProjectStatus.CANCELLED);
        assertThatThrownBy(() -> service.assign(ALICE, request(RelationshipType.LEAD_PARTNER)))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void removeKeepsTheRowAsHistory() {
        PartnerProjectEntity active = assignment();
        when(assignments.findByAccountIdAndPartner_IdAndProject_IdAndStatus("ACC-1", 1L, 2L, AssignmentStatus.ACTIVE))
                .thenReturn(Optional.of(active));
        when(assignments.saveAndFlush(any())).thenAnswer(call -> call.getArgument(0));

        service.remove(ALICE, 1L, 2L);

        assertThat(active.getStatus()).isEqualTo(AssignmentStatus.REMOVED);
        verify(assignments, never()).delete(any(PartnerProjectEntity.class));
        verify(audit).record(eq(ALICE), eq(AuditEntityType.PARTNER_PROJECT), eq(50L), eq(AuditAction.UNASSIGN), any(), any());
    }

    @Test
    void removingAnAssignmentThatDoesNotExistIsNotFound() {
        when(assignments.findByAccountIdAndPartner_IdAndProject_IdAndStatus("ACC-1", 1L, 2L, AssignmentStatus.ACTIVE))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.remove(ALICE, 1L, 2L)).isInstanceOf(DataNotFoundException.class);
    }

    @Test
    @SuppressWarnings("unchecked")
    void projectsOfAPartnerAreOnlyItsActiveAssignments() {
        when(partnerService.getPartnerInAccount("ACC-1", 1L)).thenReturn(partner(1L, PartnerStatus.ACTIVE));
        Page<PartnerProjectEntity> page = new PageImpl<>(List.of(assignment()));
        when(assignments.search(eq("ACC-1"), any(AssignmentFilter.class), any(Pageable.class))).thenReturn(page);
        AssignmentFilter filter = new AssignmentFilter();
        filter.setPartnerId(777L);                       // a value sent by the client is ignored
        filter.setStatus(AssignmentStatus.REMOVED);

        PagedResult<AssignmentDTO> result = service.findProjectsOfPartner("ACC-1", 1L, filter);

        assertThat(filter.getPartnerId()).isEqualTo(1L);
        assertThat(filter.getStatus()).isEqualTo(AssignmentStatus.ACTIVE);
        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getProjectName()).isEqualTo("Project 2");
    }

    private void givenPartnerAndProject(PartnerStatus partnerStatus, ProjectStatus projectStatus) {
        when(partnerService.getPartnerInAccount("ACC-1", 1L)).thenReturn(partner(1L, partnerStatus));
        when(projectService.getProjectInAccount("ACC-1", 2L)).thenReturn(project(2L, projectStatus));
    }

    private static AssignmentRequest request(RelationshipType type) {
        AssignmentRequest request = new AssignmentRequest();
        request.setAccountId("ACC-1");
        request.setPartnerId(1L);
        request.setProjectId(2L);
        request.setRelationshipType(type);
        return request;
    }

    private static PartnerProjectEntity assignment() {
        PartnerProjectEntity assignment = new PartnerProjectEntity();
        assignment.setId(50L);
        assignment.setAccountId("ACC-1");
        assignment.setPartner(partner(1L, PartnerStatus.ACTIVE));
        assignment.setProject(project(2L, ProjectStatus.ONGOING));
        assignment.setRelationshipType(RelationshipType.LEAD_PARTNER);
        assignment.setAssignedDate(LocalDate.of(2026, 2, 1));
        assignment.setStatus(AssignmentStatus.ACTIVE);
        return assignment;
    }
}
