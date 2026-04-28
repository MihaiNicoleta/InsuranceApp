package org.example.insuranceapp.web.dto.policy;

import org.example.insuranceapp.domain.enums.PolicyStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record PolicyDetailsResponseDTO(
        Long id,
        String policyNumber,
        PolicyStatus status,

        Long clientId,
        String clientName,

        Long brokerId,
        String brokerCode,
        String brokerName,

        Long buildingId,
        String street,
        String number,
        String buildingType,
        Long cityId,
        String cityName,
        Long countyId,
        String countyName,
        Long countryId,
        String countryName,

        Long currencyId,
        String currencyCode,

        BigDecimal basePremium,
        BigDecimal finalPremium,

        LocalDate startDate,
        LocalDate endDate,

        LocalDate cancellationDate,
        String cancellationReason,

        List<AppliedAdjustmentDTO> appliedAdjustments
) {
}
