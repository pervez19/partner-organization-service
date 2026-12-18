package com.mycompany.partnerorganizationservice.repository;

import com.mycompany.partnerorganizationservice.entity.ProjectEntity;
import com.mycompany.partnerorganizationservice.enums.ProjectStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

// Every method takes the account id: a project of another account is simply "not found".
public interface ProjectRepository extends JpaRepository<ProjectEntity, Long>, JpaSpecificationExecutor<ProjectEntity> {

    Optional<ProjectEntity> findByIdAndAccountIdAndIsDeletedFalse(Long id, String accountId);

    boolean existsByAccountIdAndProjectCodeIgnoreCaseAndIsDeletedFalse(String accountId, String projectCode);

    boolean existsByAccountIdAndProjectCodeIgnoreCaseAndIsDeletedFalseAndIdNot(String accountId, String projectCode, Long id);

    List<ProjectEntity> findTop5ByAccountIdAndIsDeletedFalseOrderByCreatedAtDesc(String accountId);

    /** Number of projects per status, counted by the database (one row per status). */
    @Query("""
            select p.status as status, count(p) as total
            from ProjectEntity p
            where p.accountId = :accountId and p.isDeleted = false
            group by p.status
            """)
    List<StatusCount> countByStatus(@Param("accountId") String accountId);

    interface StatusCount {
        ProjectStatus getStatus();

        Long getTotal();
    }
}
