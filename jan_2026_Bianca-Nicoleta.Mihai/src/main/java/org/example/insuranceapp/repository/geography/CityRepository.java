package org.example.insuranceapp.repository.geography;

import org.example.insuranceapp.domain.geography.City;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface CityRepository extends JpaRepository<City, Long> {

    Page<City> findByCountyId(Long countyId, Pageable pageable);

    @EntityGraph(attributePaths = {"county", "county.country"})
    Optional<City> findWithGeographyById(Long id);

    Optional<City> findByNameIgnoreCase(String name);

}
