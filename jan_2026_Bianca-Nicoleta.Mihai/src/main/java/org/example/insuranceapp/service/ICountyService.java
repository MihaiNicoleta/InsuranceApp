package org.example.insuranceapp.service;

import org.example.insuranceapp.web.dto.geography.CountyDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ICountyService {
    Page<CountyDTO> getCountiesByCountry(Long countryId, Pageable pageable);
}
