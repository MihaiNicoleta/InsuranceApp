package org.example.insuranceapp.web.dto.policy;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RecentPolicyDTO(
        Long id,
        String policyNumber,
        String clientName,
        String brokerName,
        BigDecimal amount,
        LocalDate date
) {
}