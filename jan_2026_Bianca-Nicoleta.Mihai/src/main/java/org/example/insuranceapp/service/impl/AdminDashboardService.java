package org.example.insuranceapp.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.insuranceapp.domain.enums.BrokerStatus;
import org.example.insuranceapp.domain.enums.PolicyStatus;
import org.example.insuranceapp.repository.broker.BrokerRepository;
import org.example.insuranceapp.repository.building.BuildingRepository;
import org.example.insuranceapp.repository.policy.PolicyRepository;
import org.example.insuranceapp.service.IAdminDashboardService;
import org.example.insuranceapp.web.dto.broker.BrokerPerformanceDTO;
import org.example.insuranceapp.web.dto.dashboard.AdminDashboardResponseDTO;
import org.example.insuranceapp.web.dto.geography.CountryDistributionDTO;
import org.example.insuranceapp.web.dto.policy.RecentPolicyDTO;
import org.springdoc.core.events.SpringDocAppInitializer;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminDashboardService implements IAdminDashboardService {

    private final BrokerRepository brokerRepository;
    private final PolicyRepository policyRepository;
    private final BuildingRepository buildingRepository;
    private final SpringDocAppInitializer springDocAppInitializer;

    @Override
    public AdminDashboardResponseDTO getDashboard() {
        long activeBrokers = brokerRepository.countBrokerByStatus(BrokerStatus.ACTIVE);
        long totalBrokers = brokerRepository.count();
        long activePolicies = policyRepository.countByStatus(PolicyStatus.ACTIVE);
        long totalPolicies = policyRepository.count();
        BigDecimal totalPremiums = policyRepository.sumPremiumsByStatus(PolicyStatus.ACTIVE);
        BigDecimal totalInsuredValue = buildingRepository.sumInsuredValue();
        List<BrokerPerformanceDTO> topBrokers = brokerRepository.findTopBrokersRaw(PageRequest.of(0, 5)).stream()
                .map(row -> new BrokerPerformanceDTO(
                        (String) row[0],
                        ((Long) row[1]),
                        (BigDecimal) row[2]
                )).toList();
        List<CountryDistributionDTO> countries =
                buildingRepository.getCountryDistribution()
                        .stream()
                        .map(row -> new CountryDistributionDTO(
                                (String) row[0],
                                ((Number) row[1]).longValue(),
                                (BigDecimal) row[2]
                        ))
                        .toList();

        System.out.println("result");

        return new AdminDashboardResponseDTO(
                activeBrokers,
                totalBrokers,
                activePolicies,
                totalPolicies,
                totalPremiums,
                totalInsuredValue,
                topBrokers,
                countries,
                List.of(
                        new RecentPolicyDTO(
                                1L,
                                "POL-2023-00156",
                                "SRL Construct Plus",
                                "Ion Popescu",
                                new BigDecimal("4200"),
                                LocalDate.of(2023, 6, 15)
                        )
                )
        );
    }
}