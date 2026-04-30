package org.example.insuranceapp.web.dto.geography;

import java.math.BigDecimal;

public record CountryDistributionDTO(
        String country,
        long buildings,
        BigDecimal totalValue
) {
}