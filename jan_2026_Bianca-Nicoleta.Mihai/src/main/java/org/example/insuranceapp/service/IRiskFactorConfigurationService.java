package org.example.insuranceapp.service;

import org.example.insuranceapp.web.dto.configuration.RiskFactorConfigurationRequestDTO;
import org.example.insuranceapp.web.dto.configuration.RiskFactorConfigurationResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IRiskFactorConfigurationService {
    Page<RiskFactorConfigurationResponseDTO> listRiskFactors(Pageable pageable);

    RiskFactorConfigurationResponseDTO createRiskFactor(RiskFactorConfigurationRequestDTO request);

    RiskFactorConfigurationResponseDTO updateRiskFactor(Long id, RiskFactorConfigurationRequestDTO request);
}
