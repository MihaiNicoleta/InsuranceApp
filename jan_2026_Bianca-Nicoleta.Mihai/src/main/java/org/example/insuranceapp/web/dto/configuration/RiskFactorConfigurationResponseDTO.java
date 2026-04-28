package org.example.insuranceapp.web.dto.configuration;

import org.example.insuranceapp.domain.enums.BuildingType;
import org.example.insuranceapp.domain.enums.RiskLevel;

import java.math.BigDecimal;

public record RiskFactorConfigurationResponseDTO(
        Long id,
        RiskLevel level,
        Long referenceId,
        BuildingType buildingType,
        BigDecimal adjustmentPercentage,
        Boolean active
) {
}
