package org.example.insuranceapp.web.dto.policy;

import java.math.BigDecimal;

public record AppliedAdjustmentDTO(
        String source,   // BROKER_COMMISSION / FEE_CONFIGURATION / RISK_FACTOR
        String code,     // ex: BROKER:1, FEE:12, RISK:CITY:5
        BigDecimal percentage
) {
}