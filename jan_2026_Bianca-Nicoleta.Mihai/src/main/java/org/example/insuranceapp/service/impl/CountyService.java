package org.example.insuranceapp.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.insuranceapp.error.ErrorCode;
import org.example.insuranceapp.error.BusinessException;
import org.example.insuranceapp.error.ErrorModel;
import org.example.insuranceapp.mapper.CountyMapper;
import org.example.insuranceapp.repository.geography.CountryRepository;
import org.example.insuranceapp.repository.geography.CountyRepository;
import org.example.insuranceapp.service.ICountyService;
import org.example.insuranceapp.web.dto.geography.CountyDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CountyService implements ICountyService {

    private final CountryRepository countryRepository;
    private final CountyRepository countyRepository;
    private final CountyMapper countyMapper;

    @Override
    public Page<CountyDTO> getCountiesByCountry(Long countryId, Pageable pageable) {
        validateCountryExists(countryId);

        return countyRepository.findByCountryId(countryId, pageable)
                .map(countyMapper::toDto);
    }

    private void validateCountryExists(Long countryId) {
        if (!countryRepository.existsById(countryId)) {
            throw new BusinessException(
                    List.of(new ErrorModel(ErrorCode.COUNTRY_NOT_FOUND))
            );
        }
    }

}
