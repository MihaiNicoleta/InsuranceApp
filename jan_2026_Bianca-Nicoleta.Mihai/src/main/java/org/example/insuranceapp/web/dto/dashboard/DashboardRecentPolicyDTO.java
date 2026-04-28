package org.example.insuranceapp.web.dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardRecentPolicyDTO {
    private Long id;
    private String number;
    private String client;
    private BigDecimal amount;
    private String status;
}