package org.example.insuranceapp.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.insuranceapp.mapper.CountryMapper;
import org.example.insuranceapp.repository.geography.CountryRepository;
import org.example.insuranceapp.service.ICountryService;
import org.example.insuranceapp.web.dto.geography.CountryDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CountryService implements ICountryService {

    private final CountryRepository countryRepository;
    private final CountryMapper countryMapper;

    @Override
    public Page<CountryDTO> getCountries(Pageable pageable) {
        return countryRepository.findAll(pageable).map(countryMapper::toDto);
    }
}