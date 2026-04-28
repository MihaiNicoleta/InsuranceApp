package org.example.insuranceapp.web.dto.dashboard;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DashboardResponseDTO {
    private Long activeClients;
    private Long insuredBuildings;
    private Long activePolicies;
    private BigDecimal annualPremiums;
    private Long totalPolicies;

    private List<DashboardRecentPolicyDTO> recentPolicies;
    private List<DashboardNewClientDTO> newClients;
}