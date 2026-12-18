package com.mycompany.partnerorganizationservice.serviceImpl;

import com.mycompany.partnerorganizationservice.dto.PartnerDTO;
import com.mycompany.partnerorganizationservice.dto.PartnerRequest;
import com.mycompany.partnerorganizationservice.entity.PartnerEntity;
import com.mycompany.partnerorganizationservice.enums.AssignmentStatus;
import com.mycompany.partnerorganizationservice.enums.AuditAction;
import com.mycompany.partnerorganizationservice.enums.AuditEntityType;
import com.mycompany.partnerorganizationservice.enums.PartnerStatus;
import com.mycompany.partnerorganizationservice.exception.ConflictException;
import com.mycompany.partnerorganizationservice.exception.DataNotFoundException;
import com.mycompany.partnerorganizationservice.exception.DuplicateException;
import com.mycompany.partnerorganizationservice.repository.PartnerProjectRepository;
import com.mycompany.partnerorganizationservice.repository.PartnerRepository;
import com.mycompany.partnerorganizationservice.service.AuditLogService;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.Optional;

import static com.mycompany.partnerorganizationservice.TestData.ALICE;
import static com.mycompany.partnerorganizationservice.TestData.partner;
import static com.mycompany.partnerorganizationservice.TestData.partnerRequest;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PartnerServiceImplTest {

    private final PartnerRepository partners = mock(PartnerRepository.class);
    private final PartnerProjectRepository assignments = mock(PartnerProjectRepository.class);
    private final AuditLogService audit = mock(AuditLogService.class);
    private final PartnerServiceImpl service = new PartnerServiceImpl(partners, assignments, audit);

    @Test
    void createSavesThePartnerInTheUsersAccountAndWritesAnAuditLog() {
        when(partners.save(any())).thenAnswer(call -> {
            PartnerEntity saved = call.getArgument(0);
            saved.setId(10L);
            return saved;
        });

        PartnerDTO created = service.create(ALICE, partnerRequest("  ACME-1 "));

        ArgumentCaptor<PartnerEntity> savedPartner = ArgumentCaptor.forClass(PartnerEntity.class);
        verify(partners).save(savedPartner.capture());
        assertThat(savedPartner.getValue().getAccountId()).isEqualTo("ACC-1");
        assertThat(savedPartner.getValue().getOrganizationCode()).isEqualTo("ACME-1"); // trimmed
        assertThat(created.getId()).isEqualTo(10L);
        verify(audit).record(eq(ALICE), eq(AuditEntityType.PARTNER), eq(10L), eq(AuditAction.CREATE), isNull(), eq(created));
    }

    @Test
    void createRejectsACodeAlreadyUsedInTheAccount() {
        when(partners.existsByAccountIdAndOrganizationCodeIgnoreCaseAndIsDeletedFalse("ACC-1", "ACME-1")).thenReturn(true);

        assertThatThrownBy(() -> service.create(ALICE, partnerRequest("ACME-1"))).isInstanceOf(DuplicateException.class);
        verify(partners, never()).save(any());
    }

    @Test
    void partnerOfAnotherAccountIsNotFound() {
        // partner 7 exists, but in ACC-2: the account-scoped query finds nothing
        when(partners.findByIdAndAccountIdAndIsDeletedFalse(7L, "ACC-1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById("ACC-1", 7L)).isInstanceOf(DataNotFoundException.class);
        assertThatThrownBy(() -> service.update(ALICE, 7L, partnerRequest("X"))).isInstanceOf(DataNotFoundException.class);
        assertThatThrownBy(() -> service.delete(ALICE, 7L)).isInstanceOf(DataNotFoundException.class);
    }

    @Test
    void updateBasedOnAnOldVersionIsAConflict() {
        PartnerEntity stored = partner(1L, PartnerStatus.ACTIVE);
        stored.setVersion(3L);
        when(partners.findByIdAndAccountIdAndIsDeletedFalse(1L, "ACC-1")).thenReturn(Optional.of(stored));
        PartnerRequest request = partnerRequest("P-1");
        request.setVersion(2L);

        assertThatThrownBy(() -> service.update(ALICE, 1L, request)).isInstanceOf(ConflictException.class);
        verify(partners, never()).saveAndFlush(any());
    }

    @Test
    void updateRejectsTheCodeOfAnotherPartner() {
        when(partners.findByIdAndAccountIdAndIsDeletedFalse(1L, "ACC-1")).thenReturn(Optional.of(partner(1L, PartnerStatus.ACTIVE)));
        when(partners.existsByAccountIdAndOrganizationCodeIgnoreCaseAndIsDeletedFalseAndIdNot("ACC-1", "P-2", 1L)).thenReturn(true);

        assertThatThrownBy(() -> service.update(ALICE, 1L, partnerRequest("P-2"))).isInstanceOf(DuplicateException.class);
    }

    @Test
    void updateAuditsTheValuesBeforeAndAfter() {
        when(partners.findByIdAndAccountIdAndIsDeletedFalse(1L, "ACC-1")).thenReturn(Optional.of(partner(1L, PartnerStatus.ACTIVE)));
        when(partners.saveAndFlush(any())).thenAnswer(call -> call.getArgument(0));

        service.update(ALICE, 1L, partnerRequest("P-1"));

        ArgumentCaptor<Object> before = ArgumentCaptor.forClass(Object.class);
        ArgumentCaptor<Object> after = ArgumentCaptor.forClass(Object.class);
        verify(audit).record(eq(ALICE), eq(AuditEntityType.PARTNER), eq(1L), eq(AuditAction.UPDATE), before.capture(), after.capture());
        assertThat(((PartnerDTO) before.getValue()).getOrganizationName()).isEqualTo("Partner 1");
        assertThat(((PartnerDTO) after.getValue()).getOrganizationName()).isEqualTo("Acme Foundation");
    }

    @Test
    void deleteOnlyMarksThePartnerAndRemovesItsActiveAssignments() {
        PartnerEntity stored = partner(1L, PartnerStatus.ACTIVE);
        when(partners.findByIdAndAccountIdAndIsDeletedFalse(1L, "ACC-1")).thenReturn(Optional.of(stored));

        service.delete(ALICE, 1L);

        assertThat(stored.getIsDeleted()).isTrue();
        assertThat(stored.getDeletedBy()).isEqualTo("alice@acme.com");
        assertThat(stored.getDeletedAt()).isNotNull();
        verify(partners, never()).delete(any(PartnerEntity.class));
        verify(assignments).removeActiveAssignmentsOfPartner(eq("ACC-1"), eq(1L), eq("alice@acme.com"), anyLong(),
                eq(AssignmentStatus.ACTIVE), eq(AssignmentStatus.REMOVED));
        verify(audit).record(eq(ALICE), eq(AuditEntityType.PARTNER), eq(1L), eq(AuditAction.DELETE), any(), isNull());
    }
}
