package org.example.insuranceapp.web.dto.reports;

import java.math.BigDecimal;

public record PolicyReportRowDTO(
        Long groupKey,
        String groupLabel,
        String currencyCode,
        Long policyCount,
        BigDecimal totalFinalPremium,
        BigDecimal totalFinalPremiumInBaseCurrency
) {
}
