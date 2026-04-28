package org.example.insuranceapp.service;

import org.example.insuranceapp.web.dto.geography.CountryDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ICountryService {
    Page<CountryDTO> getCountries(Pageable pageable);
}