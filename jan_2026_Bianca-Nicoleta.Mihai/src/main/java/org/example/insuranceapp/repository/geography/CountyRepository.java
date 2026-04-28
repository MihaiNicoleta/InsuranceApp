package org.example.insuranceapp.repository.geography;

import org.example.insuranceapp.domain.geography.County;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CountyRepository extends JpaRepository<County, Long> {
    Page<County> findByCountryId(Long countryId, Pageable pageable);

}
