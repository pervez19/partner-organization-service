package com.mycompany.partnerorganizationservice.serviceImpl;

import com.mycompany.partnerorganizationservice.filter.ProjectFilter;
import com.mycompany.partnerorganizationservice.dto.ProjectDTO;
import com.mycompany.partnerorganizationservice.dto.ProjectRequest;
import com.mycompany.partnerorganizationservice.entity.ProjectEntity;
import com.mycompany.partnerorganizationservice.enums.AssignmentStatus;
import com.mycompany.partnerorganizationservice.enums.AuditAction;
import com.mycompany.partnerorganizationservice.enums.AuditEntityType;
import com.mycompany.partnerorganizationservice.exception.BadRequestException;
import com.mycompany.partnerorganizationservice.exception.ConflictException;
import com.mycompany.partnerorganizationservice.exception.DataNotFoundException;
import com.mycompany.partnerorganizationservice.exception.DuplicateException;
import com.mycompany.partnerorganizationservice.mapper.ProjectMapper;
import com.mycompany.partnerorganizationservice.repository.PartnerProjectRepository;
import com.mycompany.partnerorganizationservice.repository.ProjectRepository;
import com.mycompany.partnerorganizationservice.security.CurrentUser;
import com.mycompany.partnerorganizationservice.service.AuditLogService;
import com.mycompany.partnerorganizationservice.service.ProjectService;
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
public class ProjectServiceImpl implements ProjectService {

    private static final Set<String> SORT_FIELDS =
            Set.of("projectName", "projectCode", "status", "startDate", "endDate", "budget", "createdAt");

    private final ProjectRepository projectRepository;
    private final PartnerProjectRepository partnerProjectRepository;
    private final AuditLogService auditLogService;

    @Override
    @Transactional
    public ProjectDTO create(CurrentUser user, ProjectRequest request) {
        checkDates(request);
        String code = request.getProjectCode().trim();
        if (projectRepository.existsByAccountIdAndProjectCodeIgnoreCaseAndIsDeletedFalse(user.getAccountId(), code)) {
            throw new DuplicateException("Project code '" + code + "' is already used by another project");
        }

        ProjectEntity project = new ProjectEntity();
        ProjectMapper.copyToEntity(request, project);
        project.setAccountId(user.getAccountId()); // always from the token, never from the request

        ProjectDTO created = ProjectMapper.entityToDto().map(projectRepository.save(project));
        auditLogService.record(user, AuditEntityType.PROJECT, created.getId(), AuditAction.CREATE, null, created);
        log.info("Project {} created in account {}", created.getId(), user.getAccountId());
        return created;
    }

    @Override
    @Transactional
    public ProjectDTO update(CurrentUser user, Long id, ProjectRequest request) {
        checkDates(request);
        ProjectEntity project = getProjectInAccount(user.getAccountId(), id);
        if (request.getVersion() != null && !request.getVersion().equals(project.getVersion())) {
            throw new ConflictException("Project " + id + " was changed by someone else");
        }
        String code = request.getProjectCode().trim();
        if (projectRepository.existsByAccountIdAndProjectCodeIgnoreCaseAndIsDeletedFalseAndIdNot(user.getAccountId(), code, id)) {
            throw new DuplicateException("Project code '" + code + "' is already used by another project");
        }

        ProjectDTO before = ProjectMapper.entityToDto().map(project);
        ProjectMapper.copyToEntity(request, project);
        // flush now so the answer already has the new version and updatedAt
        ProjectDTO after = ProjectMapper.entityToDto().map(projectRepository.saveAndFlush(project));

        auditLogService.record(user, AuditEntityType.PROJECT, id, AuditAction.UPDATE, before, after);
        log.info("Project {} updated in account {}", id, user.getAccountId());
        return after;
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectDTO findById(String accountId, Long id) {
        return ProjectMapper.entityToDto().map(getProjectInAccount(accountId, id));
    }

    @Override
    @Transactional(readOnly = true)
    @SuppressWarnings("unchecked")
    public <T> T findAll(String accountId, ProjectFilter filter) {
        if (filter.getStartDateFrom() != null && filter.getStartDateTo() != null
                && filter.getStartDateTo().isBefore(filter.getStartDateFrom())) {
            throw new BadRequestException("'Start date to' cannot be before 'start date from'");
        }
        if (filter.pagedResult()) {
            return (T) PagedResult.of(projectRepository.search(accountId, filter,
                    filter.toPageable(SORT_FIELDS, "createdAt")),
                    ProjectMapper.entityToDto());
        }
        return (T) ListResultBuilder.build(projectRepository.search(accountId, filter,
                filter.toSort(SORT_FIELDS, "createdAt")),
                ProjectMapper.entityToDto());
    }

    @Override
    @Transactional
    public void delete(CurrentUser user, Long id) {
        ProjectEntity project = getProjectInAccount(user.getAccountId(), id);
        ProjectDTO before = ProjectMapper.entityToDto().map(project);

        project.markDeleted(user.getEmail());
        projectRepository.save(project);
        int removed = partnerProjectRepository.removeActiveAssignmentsOfProject(user.getAccountId(), id, user.getEmail(),
                System.currentTimeMillis(), AssignmentStatus.ACTIVE, AssignmentStatus.REMOVED);

        auditLogService.record(user, AuditEntityType.PROJECT, id, AuditAction.DELETE, before, null);
        log.info("Project {} deleted in account {} ({} assignments removed)", id, user.getAccountId(), removed);
    }

    @Override
    @Transactional(readOnly = true)
    public ProjectEntity getProjectInAccount(String accountId, Long id) {
        // Same answer for "does not exist" and "belongs to another account": ids of other accounts reveal nothing.
        return projectRepository.findByIdAndAccountIdAndIsDeletedFalse(id, accountId)
                .orElseThrow(() -> new DataNotFoundException("Project not found: " + id));
    }

    private static void checkDates(ProjectRequest request) {
        if (request.getEndDate() != null && request.getEndDate().isBefore(request.getStartDate())) {
            throw new BadRequestException("End date cannot be before the start date");
        }
    }
}
