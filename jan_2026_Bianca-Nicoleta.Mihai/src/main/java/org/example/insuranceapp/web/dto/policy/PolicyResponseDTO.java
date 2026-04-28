package org.example.insuranceapp.web.dto.policy;

import org.example.insuranceapp.domain.enums.PolicyStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PolicyResponseDTO(
        Long id,
        String policyNumber,
        PolicyStatus status,

        Long clientId,
        Long buildingId,
        Long brokerId,
        Long currencyId,

        BigDecimal basePremium,
        BigDecimal finalPremium,

        LocalDate startDate,
        LocalDate endDate
) {
}
