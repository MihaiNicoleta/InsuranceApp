package org.example.insuranceapp.web.dto.dashboard;

import org.example.insuranceapp.web.dto.broker.BrokerPerformanceDTO;
import org.example.insuranceapp.web.dto.geography.CountryDistributionDTO;
import org.example.insuranceapp.web.dto.policy.RecentPolicyDTO;

import java.math.BigDecimal;
import java.util.List;

public record AdminDashboardResponseDTO(
        long activeBrokers,
        long totalBrokers,
        long activePolicies,
        long totalPolicies,
        BigDecimal totalPremiums,
        BigDecimal totalCoverage,
        List<BrokerPerformanceDTO> topBrokers,
        List<CountryDistributionDTO> countryDistribution,
        List<RecentPolicyDTO> recentPolicies
) {
}