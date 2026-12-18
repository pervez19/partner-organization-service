package com.mycompany.partnerorganizationservice.serviceImpl;

import com.mycompany.partnerorganizationservice.dto.AssignmentDTO;
import com.mycompany.partnerorganizationservice.dto.AssignmentRequest;
import com.mycompany.partnerorganizationservice.dto.ListFilters.AssignmentFilter;
import com.mycompany.partnerorganizationservice.dto.PageQuery;
import com.mycompany.partnerorganizationservice.dto.PageResponse;
import com.mycompany.partnerorganizationservice.entity.PartnerEntity;
import com.mycompany.partnerorganizationservice.entity.PartnerProjectEntity;
import com.mycompany.partnerorganizationservice.entity.ProjectEntity;
import com.mycompany.partnerorganizationservice.enums.AssignmentStatus;
import com.mycompany.partnerorganizationservice.enums.AuditAction;
import com.mycompany.partnerorganizationservice.enums.AuditEntityType;
import com.mycompany.partnerorganizationservice.enums.PartnerStatus;
import com.mycompany.partnerorganizationservice.enums.ProjectStatus;
import com.mycompany.partnerorganizationservice.exception.BadRequestException;
import com.mycompany.partnerorganizationservice.exception.DataNotFoundException;
import com.mycompany.partnerorganizationservice.exception.DuplicateException;
import com.mycompany.partnerorganizationservice.mapper.AssignmentMapper;
import com.mycompany.partnerorganizationservice.mapper.MapperUtils;
import com.mycompany.partnerorganizationservice.repository.PartnerProjectRepository;
import com.mycompany.partnerorganizationservice.security.CurrentUser;
import com.mycompany.partnerorganizationservice.service.AuditLogService;
import com.mycompany.partnerorganizationservice.service.PartnerProjectService;
import com.mycompany.partnerorganizationservice.service.PartnerService;
import com.mycompany.partnerorganizationservice.service.ProjectService;
import com.mycompany.partnerorganizationservice.specification.AssignmentSpecification;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class PartnerProjectServiceImpl implements PartnerProjectService {

    private static final Set<String> SORT_FIELDS = Set.of("assignedDate", "relationshipType", "createdAt");

    private final PartnerProjectRepository partnerProjectRepository;
    private final PartnerService partnerService;
    private final ProjectService projectService;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public AssignmentDTO assign(CurrentUser user, AssignmentRequest request) {
        Long partnerId = request.getPartnerId();
        Long projectId = request.getProjectId();
        // both must exist in the user's account (404 otherwise, also for ids of another account)
        PartnerEntity partner = partnerService.getPartnerInAccount(user.getAccountId(), partnerId);
        ProjectEntity project = projectService.getProjectInAccount(user.getAccountId(), projectId);

        if (partner.getStatus() == PartnerStatus.SUSPENDED) {
            throw new BadRequestException("A suspended partner cannot be assigned to a project");
        }
        if (project.getStatus() == ProjectStatus.CANCELLED) {
            throw new BadRequestException("Partners cannot be assigned to a cancelled project");
        }
        if (partnerProjectRepository.existsByAccountIdAndPartner_IdAndProject_IdAndStatus(
                user.getAccountId(), partnerId, projectId, AssignmentStatus.ACTIVE)) {
            throw new DuplicateException("This partner is already assigned to this project");
        }

        PartnerProjectEntity assignment = new PartnerProjectEntity();
        assignment.setAccountId(user.getAccountId());
        assignment.setPartner(partner);
        assignment.setProject(project);
        assignment.setStatus(AssignmentStatus.ACTIVE);
        copyRequest(request, assignment);

        AssignmentDTO created = AssignmentMapper.toDto(partnerProjectRepository.save(assignment));
        auditLogService.record(user, AuditEntityType.PARTNER_PROJECT, created.getId(), AuditAction.ASSIGN, null, created);
        log.info("Partner {} assigned to project {} in account {}", partnerId, projectId, user.getAccountId());
        return created;
    }

    @Override
    @Transactional
    public AssignmentDTO update(CurrentUser user, AssignmentRequest request) {
        PartnerProjectEntity assignment =
                getActiveAssignment(user.getAccountId(), request.getPartnerId(), request.getProjectId());
        AssignmentDTO before = AssignmentMapper.toDto(assignment);

        copyRequest(request, assignment);
        AssignmentDTO after = AssignmentMapper.toDto(partnerProjectRepository.saveAndFlush(assignment));

        auditLogService.record(user, AuditEntityType.PARTNER_PROJECT, assignment.getId(), AuditAction.UPDATE, before, after);
        log.info("Assignment {} updated in account {}", assignment.getId(), user.getAccountId());
        return after;
    }

    @Override
    @Transactional
    public void remove(CurrentUser user, Long partnerId, Long projectId) {
        PartnerProjectEntity assignment = getActiveAssignment(user.getAccountId(), partnerId, projectId);
        AssignmentDTO before = AssignmentMapper.toDto(assignment);

        assignment.setStatus(AssignmentStatus.REMOVED);
        AssignmentDTO after = AssignmentMapper.toDto(partnerProjectRepository.saveAndFlush(assignment));

        auditLogService.record(user, AuditEntityType.PARTNER_PROJECT, assignment.getId(), AuditAction.UNASSIGN, before, after);
        log.info("Partner {} removed from project {} in account {}", partnerId, projectId, user.getAccountId());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AssignmentDTO> findAll(String accountId, AssignmentFilter filter, PageQuery pageQuery) {
        return PageResponse.of(
                partnerProjectRepository.findAll(AssignmentSpecification.build(accountId, filter),
                        pageQuery.toPageable(SORT_FIELDS, "createdAt")),
                AssignmentMapper::toDto);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AssignmentDTO> findProjectsOfPartner(String accountId, Long partnerId,
                                                             AssignmentFilter filter, PageQuery pageQuery) {
        partnerService.getPartnerInAccount(accountId, partnerId); // 404 for unknown / other account's partner
        filter.setPartnerId(partnerId);
        filter.setStatus(AssignmentStatus.ACTIVE);
        return findAll(accountId, filter, pageQuery);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<AssignmentDTO> findPartnersOfProject(String accountId, Long projectId,
                                                             AssignmentFilter filter, PageQuery pageQuery) {
        projectService.getProjectInAccount(accountId, projectId); // 404 for unknown / other account's project
        filter.setProjectId(projectId);
        filter.setStatus(AssignmentStatus.ACTIVE);
        return findAll(accountId, filter, pageQuery);
    }

    private PartnerProjectEntity getActiveAssignment(String accountId, Long partnerId, Long projectId) {
        return partnerProjectRepository
                .findByAccountIdAndPartner_IdAndProject_IdAndStatus(accountId, partnerId, projectId, AssignmentStatus.ACTIVE)
                .orElseThrow(() -> new DataNotFoundException("This partner is not assigned to this project"));
    }

    private static void copyRequest(AssignmentRequest request, PartnerProjectEntity assignment) {
        assignment.setRelationshipType(request.getRelationshipType());
        assignment.setAssignedDate(request.getAssignedDate() != null ? request.getAssignedDate() : LocalDate.now());
        assignment.setRemarks(MapperUtils.clean(request.getRemarks()));
    }
}
