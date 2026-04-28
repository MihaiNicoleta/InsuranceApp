package org.example.insuranceapp.service;

import org.example.insuranceapp.web.dto.geography.CityDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface ICityService {
    Page<CityDTO> getCitiesByCounty(Long countyId, Pageable pageable);
}