package org.example.insuranceapp.repository.policy;

import org.example.insuranceapp.domain.enums.PolicyStatus;
import org.example.insuranceapp.domain.policy.Policy;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface PolicyRepository extends JpaRepository<Policy, Long> {

    @EntityGraph(attributePaths = {
            "client",
            "building",
            "building.city",
            "building.city.county",
            "building.city.county.country",
            "broker",
            "currency",
            "appliedAdjustment"
    })
    Optional<Policy> findWithDetailsById(Long id);

    @Query("""
                select p from Policy p
                where (:clientId is null or p.client.id = :clientId)
                  and (:brokerId is null or p.broker.id = :brokerId)
                  and (:status is null or p.status = :status)
                  and (cast(:startDate as date) is null or p.startDate >= :startDate)
                  and (cast(:endDate as date) is null or p.endDate <= :endDate)
            """)
    Page<Policy> findAllFiltered(@Param("clientId") Long clientId,
                                 @Param("brokerId") Long brokerId,
                                 @Param("status") PolicyStatus status,
                                 @Param("startDate") LocalDate startDate,
                                 @Param("endDate") LocalDate endDate,
                                 Pageable pageable);

    @Modifying
    @Transactional
    @Query("""
                update Policy p
                set p.status = :expiredStatus
                where p.status = :activeStatus
                  and p.endDate < :today
            """)
    int expirePolicies(@Param("today") LocalDate today,
                       @Param("activeStatus") PolicyStatus activeStatus,
                       @Param("expiredStatus") PolicyStatus expiredStatus);

    long count();

    long countByStatus(PolicyStatus status);

    List<Policy> findTop5ByOrderByIdDesc();

    @Query("""
                select coalesce(sum(p.basePremium), 0)
                from Policy p
                where p.status = :status
            """)
    BigDecimal sumPremiumsByStatus(@Param("status") PolicyStatus status);

}
