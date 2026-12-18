package com.mycompany.partnerorganizationservice.serviceImpl;

import com.mycompany.partnerorganizationservice.filter.PartnerFilter;
import com.mycompany.partnerorganizationservice.dto.PartnerDTO;
import com.mycompany.partnerorganizationservice.dto.PartnerRequest;
import com.mycompany.partnerorganizationservice.entity.PartnerEntity;
import com.mycompany.partnerorganizationservice.enums.AssignmentStatus;
import com.mycompany.partnerorganizationservice.enums.AuditAction;
import com.mycompany.partnerorganizationservice.enums.AuditEntityType;
import com.mycompany.partnerorganizationservice.exception.ConflictException;
import com.mycompany.partnerorganizationservice.exception.DataNotFoundException;
import com.mycompany.partnerorganizationservice.exception.DuplicateException;
import com.mycompany.partnerorganizationservice.mapper.PartnerMapper;
import com.mycompany.partnerorganizationservice.repository.PartnerProjectRepository;
import com.mycompany.partnerorganizationservice.repository.PartnerRepository;
import com.mycompany.partnerorganizationservice.security.CurrentUser;
import com.mycompany.partnerorganizationservice.service.AuditLogService;
import com.mycompany.partnerorganizationservice.service.PartnerService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Set;
import com.mycompany.partnerorganizationservice.dto.PagedResult;
import com.mycompany.partnerorganizationservice.mapper.ListResultBuilder;

@Slf4j
@Service
@RequiredArgsConstructor
public class PartnerServiceImpl implements PartnerService {

    private static final Set<String> SORT_FIELDS = Set.of("organizationName", "organizationCode", "status", "createdAt", "updatedAt");

    private final PartnerRepository partnerRepository;
    private final PartnerProjectRepository partnerProjectRepository;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public PartnerDTO create(CurrentUser user, PartnerRequest request) {
        String code = request.getOrganizationCode().trim();
        if (partnerRepository.existsByAccountIdAndOrganizationCodeIgnoreCaseAndIsDeletedFalse(user.getAccountId(), code)) {
            throw new DuplicateException("Organization code '" + code + "' is already used by another partner");
        }

        PartnerEntity partner = new PartnerEntity();
        PartnerMapper.copyToEntity(request, partner);
        partner.setAccountId(user.getAccountId()); // always from the token, never from the request

        PartnerDTO created = PartnerMapper.entityToDto().map(partnerRepository.save(partner));
        auditLogService.record(user, AuditEntityType.PARTNER, created.getId(), AuditAction.CREATE, null, created);
        log.info("Partner {} created in account {}", created.getId(), user.getAccountId());
        return created;
    }

    @Override
    @Transactional
    public PartnerDTO update(CurrentUser user, Long id, PartnerRequest request) {
        PartnerEntity partner = getPartnerInAccount(user.getAccountId(), id);
        if (request.getVersion() != null && !request.getVersion().equals(partner.getVersion())) {
            throw new ConflictException("Partner " + id + " was changed by someone else");
        }
        String code = request.getOrganizationCode().trim();
        if (partnerRepository.existsByAccountIdAndOrganizationCodeIgnoreCaseAndIsDeletedFalseAndIdNot(user.getAccountId(), code, id)) {
            throw new DuplicateException("Organization code '" + code + "' is already used by another partner");
        }

        PartnerDTO before = PartnerMapper.entityToDto().map(partner);
        PartnerMapper.copyToEntity(request, partner);
        // flush now so the answer already has the new version and updatedAt
        PartnerDTO after = PartnerMapper.entityToDto().map(partnerRepository.saveAndFlush(partner));

        auditLogService.record(user, AuditEntityType.PARTNER, id, AuditAction.UPDATE, before, after);
        log.info("Partner {} updated in account {}", id, user.getAccountId());
        return after;
    }

    @Override
    @Transactional(readOnly = true)
    public PartnerDTO findById(String accountId, Long id) {
        return PartnerMapper.entityToDto().map(getPartnerInAccount(accountId, id));
    }

    @Override
    @Transactional(readOnly = true)
    @SuppressWarnings("unchecked")
    public <T> T findAll(String accountId, PartnerFilter filter) {
        if (filter.pagedResult()) {
            return (T) PagedResult.of(partnerRepository.search(accountId, filter,
                    filter.toPageable(SORT_FIELDS, "createdAt")),
                    PartnerMapper.entityToDto());
        }
        return (T) ListResultBuilder.build(partnerRepository.search(accountId, filter,
                filter.toSort(SORT_FIELDS, "createdAt")),
                PartnerMapper.entityToDto());
    }

    @Override
    @Transactional
    public void delete(CurrentUser user, Long id) {
        PartnerEntity partner = getPartnerInAccount(user.getAccountId(), id);
        PartnerDTO before = PartnerMapper.entityToDto().map(partner);

        partner.markDeleted(user.getEmail());
        partnerRepository.save(partner);
        int removed = partnerProjectRepository.removeActiveAssignmentsOfPartner(user.getAccountId(), id, user.getEmail(),
                System.currentTimeMillis(), AssignmentStatus.ACTIVE, AssignmentStatus.REMOVED);

        auditLogService.record(user, AuditEntityType.PARTNER, id, AuditAction.DELETE, before, null);
        log.info("Partner {} deleted in account {} ({} assignments removed)", id, user.getAccountId(), removed);
    }

    @Override
    @Transactional(readOnly = true)
    public PartnerEntity getPartnerInAccount(String accountId, Long id) {
        // Same answer for "does not exist" and "belongs to another account": ids of other accounts reveal nothing.
        return partnerRepository.findByIdAndAccountIdAndIsDeletedFalse(id, accountId)
                .orElseThrow(() -> new DataNotFoundException("Partner not found: " + id));
    }
}
