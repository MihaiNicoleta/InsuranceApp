package org.example.insuranceapp.repository.geography;

import org.example.insuranceapp.domain.geography.Country;
import org.springframework.data.jpa.repository.JpaRepository;


public interface CountryRepository extends JpaRepository<Country, Long> {


}