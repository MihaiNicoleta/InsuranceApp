package org.example.insuranceapp.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.insuranceapp.error.ErrorCode;
import org.example.insuranceapp.error.BusinessException;
import org.example.insuranceapp.error.ErrorModel;
import org.example.insuranceapp.mapper.CityMapper;
import org.example.insuranceapp.repository.geography.CityRepository;
import org.example.insuranceapp.repository.geography.CountyRepository;
import org.example.insuranceapp.service.ICityService;
import org.example.insuranceapp.web.dto.geography.CityDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CityService implements ICityService {

    private final CityRepository cityRepository;
    private final CountyRepository countyRepository;
    private final CityMapper cityMapper;

    @Override
    public Page<CityDTO> getCitiesByCounty(Long countyId, Pageable pageable) {
        validateCountyExists(countyId);

        return cityRepository.findByCountyId(countyId, pageable)
                .map(cityMapper::toDto);
    }

    private void validateCountyExists(Long countyId) {
        if (!countyRepository.existsById(countyId)) {
            throw new BusinessException(
                    List.of(new ErrorModel(ErrorCode.COUNTY_NOT_FOUND))
            );
        }
    }
}