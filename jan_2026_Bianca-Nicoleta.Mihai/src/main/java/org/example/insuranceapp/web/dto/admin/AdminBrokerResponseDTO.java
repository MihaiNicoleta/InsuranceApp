package org.example.insuranceapp.web.dto.admin;

import org.example.insuranceapp.domain.enums.BrokerStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record AdminBrokerResponseDTO(
        Long id,
        String brokerCode,
        String name,
        String email,
        String phone,
        BrokerStatus status,
        BigDecimal commissionPercentage,
        boolean userEnabled,
        Instant createdAt,
        Instant updatedAt
) {
}