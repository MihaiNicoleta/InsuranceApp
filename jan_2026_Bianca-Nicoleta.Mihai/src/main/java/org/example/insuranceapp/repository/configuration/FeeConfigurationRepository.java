package org.example.insuranceapp.repository.configuration;

import org.example.insuranceapp.domain.configuration.FeeConfiguration;
import org.example.insuranceapp.domain.enums.FeeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface FeeConfigurationRepository extends JpaRepository<FeeConfiguration, Long> {
    @Query("""
            select f from FeeConfiguration f where f.active = true and f.effectiveFrom <= :date and (f.effectiveTo is null or f.effectiveTo >= :date)
            """)
    List<FeeConfiguration> findActiveValidAt(@Param("date") LocalDate date);

    @Query("""
            select count(f) from FeeConfiguration f
            where f.active = true
              and f.type = :type
              and (:excludeId is null or f.id <> :excludeId)
              and f.effectiveFrom <= :newTo
              and (f.effectiveTo is null or f.effectiveTo >= :newFrom)
            """)
    long countOverlappingActiveByType(
            @Param("type") FeeType type,
            @Param("newFrom") LocalDate newFrom,
            @Param("newTo") LocalDate newTo,
            @Param("excludeId") Long excludeId
    );

    @Query("""
            select count(f)
            from FeeConfiguration f
            where f.active = true
              and f.type = :type
              and lower(f.name) = lower(:name)
              and (:excludeId is null or f.id <> :excludeId)
              and f.effectiveFrom <= :newTo
              and (f.effectiveTo is null or f.effectiveTo >= :newFrom)
            """)
    long countOverlappingActiveByTypeAndName(
            @Param("type") FeeType type,
            @Param("name") String name,
            @Param("newFrom") LocalDate newFrom,
            @Param("newTo") LocalDate newTo,
            @Param("excludeId") Long excludeId
    );

}
