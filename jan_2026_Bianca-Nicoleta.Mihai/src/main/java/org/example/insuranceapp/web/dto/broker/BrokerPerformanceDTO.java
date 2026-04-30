package org.example.insuranceapp.web.dto.broker;


import java.math.BigDecimal;

public record BrokerPerformanceDTO(
        String brokerName,
        long activePolicies,
        BigDecimal totalPremium
) {
}