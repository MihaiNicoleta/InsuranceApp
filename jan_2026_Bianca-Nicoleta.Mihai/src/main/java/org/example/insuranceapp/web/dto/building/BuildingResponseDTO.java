package org.example.insuranceapp.web.dto.building;

import org.example.insuranceapp.domain.enums.BuildingType;
import org.example.insuranceapp.domain.enums.RiskIndicator;

import java.math.BigDecimal;
import java.util.Set;


public record BuildingResponseDTO(
        Long id,
        Long ownerClientId,

        Long cityId,
        String cityName,
        Long countyId,
        String countyName,
        Long countryId,
        String countryName,

        String street,
        String number,
        Integer constructionYear,
        BuildingType buildingType,
        Integer floors,

        BigDecimal surfaceArea,
        BigDecimal insuredValue,

        Set<RiskIndicator> riskIndicators
) {
}