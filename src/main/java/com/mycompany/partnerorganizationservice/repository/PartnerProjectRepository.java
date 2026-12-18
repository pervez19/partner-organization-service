package com.mycompany.partnerorganizationservice.repository;

import com.mycompany.partnerorganizationservice.entity.PartnerProjectEntity;
import com.mycompany.partnerorganizationservice.enums.AssignmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface PartnerProjectRepository extends JpaRepository<PartnerProjectEntity, Long>,
        JpaSpecificationExecutor<PartnerProjectEntity> {

    /** Lists load the partner and project in the same query, so showing their names costs no extra query per row. */
    @Override
    @EntityGraph(attributePaths = {"partner", "project"})
    Page<PartnerProjectEntity> findAll(Specification<PartnerProjectEntity> specification, Pageable pageable);

    @EntityGraph(attributePaths = {"partner", "project"})
    Optional<PartnerProjectEntity> findByAccountIdAndPartner_IdAndProject_IdAndStatus(
            String accountId, Long partnerId, Long projectId, AssignmentStatus status);

    boolean existsByAccountIdAndPartner_IdAndProject_IdAndStatus(
            String accountId, Long partnerId, Long projectId, AssignmentStatus status);

    /** When a partner is deleted, all its active assignments are removed in one statement. */
    @Modifying
    @Query("""
            update PartnerProjectEntity pp
            set pp.status = :removed, pp.updatedBy = :email, pp.updatedAt = :now
            where pp.accountId = :accountId and pp.partner.id = :partnerId and pp.status = :active
            """)
    int removeActiveAssignmentsOfPartner(@Param("accountId") String accountId, @Param("partnerId") Long partnerId,
                                         @Param("email") String email, @Param("now") Long now,
                                         @Param("active") AssignmentStatus active, @Param("removed") AssignmentStatus removed);

    /** When a project is deleted, all its active assignments are removed in one statement. */
    @Modifying
    @Query("""
            update PartnerProjectEntity pp
            set pp.status = :removed, pp.updatedBy = :email, pp.updatedAt = :now
            where pp.accountId = :accountId and pp.project.id = :projectId and pp.status = :active
            """)
    int removeActiveAssignmentsOfProject(@Param("accountId") String accountId, @Param("projectId") Long projectId,
                                         @Param("email") String email, @Param("now") Long now,
                                         @Param("active") AssignmentStatus active, @Param("removed") AssignmentStatus removed);

    /** Partners with the most active projects, counted by the database. The Pageable limits the rows (top N). */
    @Query("""
            select pp.partner.id as partnerId, pp.partner.organizationName as partnerName, count(pp) as total
            from PartnerProjectEntity pp
            where pp.accountId = :accountId and pp.status = :status
            group by pp.partner.id, pp.partner.organizationName
            order by count(pp) desc
            """)
    List<PartnerProjectCount> countProjectsPerPartner(@Param("accountId") String accountId,
                                                      @Param("status") AssignmentStatus status,
                                                      Pageable limit);

    interface PartnerProjectCount {
        Long getPartnerId();

        String getPartnerName();

        Long getTotal();
    }
}
