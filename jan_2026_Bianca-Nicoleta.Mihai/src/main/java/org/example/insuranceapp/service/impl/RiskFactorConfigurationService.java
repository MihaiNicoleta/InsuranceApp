package org.example.insuranceapp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.insuranceapp.domain.configuration.RiskFactorConfiguration;
import org.example.insuranceapp.domain.enums.RiskLevel;
import org.example.insuranceapp.error.BusinessException;
import org.example.insuranceapp.error.ErrorCode;
import org.example.insuranceapp.error.ErrorModel;
import org.example.insuranceapp.mapper.RiskFactorConfigurationMapper;
import org.example.insuranceapp.repository.configuration.RiskFactorConfigurationRepository;
import org.example.insuranceapp.repository.geography.CityRepository;
import org.example.insuranceapp.repository.geography.CountryRepository;
import org.example.insuranceapp.repository.geography.CountyRepository;
import org.example.insuranceapp.service.IRiskFactorConfigurationService;
import org.example.insuranceapp.web.dto.configuration.RiskFactorConfigurationRequestDTO;
import org.example.insuranceapp.web.dto.configuration.RiskFactorConfigurationResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class RiskFactorConfigurationService implements IRiskFactorConfigurationService {

    private final RiskFactorConfigurationRepository riskRepo;
    private final RiskFactorConfigurationMapper riskMapper;

    private final CountryRepository countryRepository;
    private final CountyRepository countyRepository;
    private final CityRepository cityRepository;

    @Override
    @Transactional(readOnly = true)
    public Page<RiskFactorConfigurationResponseDTO> listRiskFactors(Pageable pageable) {
        return riskRepo.findAll(pageable).map(riskMapper::toDto);
    }

    @Override
    public RiskFactorConfigurationResponseDTO createRiskFactor(RiskFactorConfigurationRequestDTO request) {
        validateTargetAndReferenceExists(request);

        RiskFactorConfiguration entity = riskMapper.toEntity(request);
        RiskFactorConfiguration saved = riskRepo.save(entity);

        log.info("RiskFactorConfiguration created: id={}, level={}, refId={}, bType={}, pct={}, active={}",
                saved.getId(), saved.getLevel(), saved.getReferenceId(), saved.getBuildingType(),
                saved.getAdjustmentPercentage(), saved.isActive());

        return riskMapper.toDto(saved);
    }

    @Override
    public RiskFactorConfigurationResponseDTO updateRiskFactor(Long id, RiskFactorConfigurationRequestDTO request) {
        RiskFactorConfiguration existing = riskRepo.findById(id)
                .orElseThrow(() -> new BusinessException(
                        List.of(new ErrorModel(ErrorCode.RISK_FACTOR_CONFIGURATION_NOT_FOUND))
                ));

        validateTargetAndReferenceExists(request);

        existing.setLevel(request.level());
        existing.setReferenceId(request.referenceId());
        existing.setBuildingType(request.buildingType());
        existing.setAdjustmentPercentage(request.adjustmentPercentage());
        existing.setActive(request.active());

        RiskFactorConfiguration saved = riskRepo.save(existing);

        log.info("RiskFactorConfiguration updated: id={}, level={}, refId={}, bType={}, pct={}, active={}",
                saved.getId(), saved.getLevel(), saved.getReferenceId(), saved.getBuildingType(),
                saved.getAdjustmentPercentage(), saved.isActive());

        return riskMapper.toDto(saved);
    }

    private void validateTargetAndReferenceExists(RiskFactorConfigurationRequestDTO request) {
        RiskLevel level = request.level();

        // validate target (referenceId vs buildingType)
        if (level == RiskLevel.BUILDING_TYPE) {
            if (request.buildingType() == null || request.referenceId() != null) {
                throw new BusinessException(List.of(new ErrorModel(ErrorCode.INVALID_RISK_FACTOR_TARGET)));
            }
            return; // no need to validate referenceId in DB
        }

        // COUNTRY/COUNTY/CITY
        if (request.referenceId() == null || request.buildingType() != null) {
            throw new BusinessException(List.of(new ErrorModel(ErrorCode.INVALID_RISK_FACTOR_TARGET)));
        }

        // verify if referenceId exists
        boolean exists = switch (level) {
            case COUNTRY -> countryRepository.existsById(request.referenceId());
            case COUNTY -> countyRepository.existsById(request.referenceId());
            case CITY -> cityRepository.existsById(request.referenceId());
            default -> false;
        };

        if (!exists) {
            throw new BusinessException(List.of(new ErrorModel(ErrorCode.RISK_REFERENCE_NOT_FOUND)));
        }
    }
}

