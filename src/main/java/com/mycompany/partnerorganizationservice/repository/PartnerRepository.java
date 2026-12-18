package com.mycompany.partnerorganizationservice.repository;

import com.mycompany.partnerorganizationservice.entity.PartnerEntity;
import com.mycompany.partnerorganizationservice.enums.PartnerStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

// Every method takes the account id: a partner of another account is simply "not found".
public interface PartnerRepository extends JpaRepository<PartnerEntity, Long>, JpaSpecificationExecutor<PartnerEntity> {

    Optional<PartnerEntity> findByIdAndAccountIdAndIsDeletedFalse(Long id, String accountId);

    boolean existsByAccountIdAndOrganizationCodeIgnoreCaseAndIsDeletedFalse(String accountId, String organizationCode);

    boolean existsByAccountIdAndOrganizationCodeIgnoreCaseAndIsDeletedFalseAndIdNot(String accountId, String organizationCode, Long id);

    List<PartnerEntity> findTop5ByAccountIdAndIsDeletedFalseOrderByCreatedAtDesc(String accountId);

    /** Number of partners per status, counted by the database (one row per status). */
    @Query("""
            select p.status as status, count(p) as total
            from PartnerEntity p
            where p.accountId = :accountId and p.isDeleted = false
            group by p.status
            """)
    List<StatusCount> countByStatus(@Param("accountId") String accountId);

    interface StatusCount {
        PartnerStatus getStatus();

        Long getTotal();
    }
}
