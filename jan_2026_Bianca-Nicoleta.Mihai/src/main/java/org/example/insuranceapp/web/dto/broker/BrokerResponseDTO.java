package org.example.insuranceapp.web.dto.broker;

import org.example.insuranceapp.domain.enums.BrokerStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record BrokerResponseDTO(
        Long id,
        String brokerCode,
        String name,
        String email,
        String phone,
        BrokerStatus status,
        BigDecimal commissionPercentage,
        Instant createdAt,
        Instant updatedAt
) {
}
