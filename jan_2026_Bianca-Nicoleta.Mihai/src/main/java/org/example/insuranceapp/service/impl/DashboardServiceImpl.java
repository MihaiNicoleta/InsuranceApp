package org.example.insuranceapp.service.impl;

import lombok.RequiredArgsConstructor;
import org.example.insuranceapp.domain.client.Client;
import org.example.insuranceapp.domain.enums.PolicyStatus;
import org.example.insuranceapp.repository.building.BuildingRepository;
import org.example.insuranceapp.repository.client.ClientRepository;
import org.example.insuranceapp.repository.policy.PolicyRepository;
import org.example.insuranceapp.service.IDashboardService;
import org.example.insuranceapp.web.dto.dashboard.DashboardNewClientDTO;
import org.example.insuranceapp.web.dto.dashboard.DashboardRecentPolicyDTO;
import org.example.insuranceapp.web.dto.dashboard.DashboardResponseDTO;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements IDashboardService {

    private final ClientRepository clientRepository;
    private final BuildingRepository buildingRepository;
    private final PolicyRepository policyRepository;

    @Override
    public DashboardResponseDTO getDashboard() {
        long activeClients = clientRepository.count();
        long insuredBuildings = buildingRepository.count();
        long activePolicies = policyRepository.countByStatus(PolicyStatus.ACTIVE);
        long totalPolicies = policyRepository.count();

        BigDecimal annualPremiums = policyRepository.sumPremiumsByStatus(PolicyStatus.ACTIVE);
        if (annualPremiums == null) {
            annualPremiums = BigDecimal.ZERO;
        }

        List<DashboardRecentPolicyDTO> recentPolicies =
                policyRepository.findTop5ByOrderByIdDesc()
                        .stream()
                        .map(policy -> DashboardRecentPolicyDTO.builder()
                                .id(policy.getId())
                                .number(policy.getPolicyNumber()) // sau getNumber()
                                .client(policy.getClient().getName())
                                .amount(policy.getBasePremium())   // sau getTotalPremium()
                                .status(policy.getStatus().name())
                                .build())
                        .toList();

        List<DashboardNewClientDTO> newClients =
                clientRepository.findTop5ByOrderByIdDesc()
                        .stream()
                        .map(client -> DashboardNewClientDTO.builder()
                                .id(client.getId())
                                .name(client.getName())
                                .location(client.getAddressLine() != null ? client.getAddressLine() : "-")
                                .build())
                        .toList();

        return DashboardResponseDTO.builder()
                .activeClients(activeClients)
                .insuredBuildings(insuredBuildings)
                .activePolicies(activePolicies)
                .annualPremiums(annualPremiums)
                .totalPolicies(totalPolicies)
                .recentPolicies(recentPolicies)
                .newClients(newClients)
                .build();
    }

    private String buildLocation(Client client) {
        return client.getAddressLine() != null ? client.getAddressLine() : "-";
    }
}