package org.example.insuranceapp.web.dto.configuration;

import org.example.insuranceapp.domain.enums.FeeType;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FeeConfigurationResponseDTO(
        Long id,
        String name,
        FeeType type,
        BigDecimal percentage,
        LocalDate effectiveFrom,
        LocalDate effectiveTo,
        Boolean active
) {
}
