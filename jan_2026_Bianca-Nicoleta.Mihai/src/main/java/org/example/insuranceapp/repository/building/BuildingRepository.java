package org.example.insuranceapp.repository.building;

import org.example.insuranceapp.domain.building.Building;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface BuildingRepository extends JpaRepository<Building, Long> {

    Page<Building> findByOwnerId(Long clientId, Pageable pageable);

    @EntityGraph(attributePaths = {"owner", "city", "city.county", "city.county.country"})
    Optional<Building> findWithGeographyById(Long id);

    long count();

    @Query("""
                select coalesce(sum(b.insuredValue), 0)
                from Building b
            """)
    BigDecimal sumInsuredValue();

    @Query("""
                select 
                    country.name,
                    count(b.id),
                    coalesce(sum(b.insuredValue), 0)
                from Building b
                join b.city city
                join city.county county
                join county.country country
                group by country.name
                order by coalesce(sum(b.insuredValue), 0) desc
            """)
    List<Object[]> getCountryDistribution();

}