package org.example.insuranceapp.repository.building;


import org.example.insuranceapp.domain.building.Building;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BuildingRepository extends JpaRepository<Building, Long> {

    Page<Building> findByOwnerId(Long clientId, Pageable pageable);

    @EntityGraph(attributePaths = {"owner", "city", "city.county", "city.county.country"})
    Optional<Building> findWithGeographyById(Long id);
    long count();
}