package org.example.insuranceapp.service;

import org.example.insuranceapp.web.dto.configuration.FeeConfigurationRequestDTO;
import org.example.insuranceapp.web.dto.configuration.FeeConfigurationResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IFeeConfigurationService {
    Page<FeeConfigurationResponseDTO> listFees(Pageable pageable);

    FeeConfigurationResponseDTO createFee(FeeConfigurationRequestDTO request);

    FeeConfigurationResponseDTO updateFee(Long id, FeeConfigurationRequestDTO request);
}
