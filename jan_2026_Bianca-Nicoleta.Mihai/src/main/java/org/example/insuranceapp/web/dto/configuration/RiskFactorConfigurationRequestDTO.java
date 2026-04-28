package org.example.insuranceapp.web.dto.configuration;

import jakarta.validation.constraints.*;
import org.example.insuranceapp.domain.enums.BuildingType;
import org.example.insuranceapp.domain.enums.RiskLevel;

import java.math.BigDecimal;

public record RiskFactorConfigurationRequestDTO(
        @NotNull RiskLevel level,

        // mandatory for COUNTRY/COUNTY/CITY, null for BUILDING_TYPE
        Long referenceId,

        // mandatory for BUILDING_TYPE, null for anything else
        BuildingType buildingType,

        @NotNull
        @Digits(integer = 4, fraction = 4)
        BigDecimal adjustmentPercentage,

        @NotNull Boolean active
) {
}
