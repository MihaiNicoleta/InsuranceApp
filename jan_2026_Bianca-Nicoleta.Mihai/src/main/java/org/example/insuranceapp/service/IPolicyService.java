package org.example.insuranceapp.service;

import org.example.insuranceapp.domain.enums.PolicyStatus;
import org.example.insuranceapp.web.dto.policy.PolicyCancelRequestDTO;
import org.example.insuranceapp.web.dto.policy.PolicyCreateRequestDTO;
import org.example.insuranceapp.web.dto.policy.PolicyDetailsResponseDTO;
import org.example.insuranceapp.web.dto.policy.PolicyResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

public interface IPolicyService {

    PolicyResponseDTO createDraftPolicy(PolicyCreateRequestDTO request);

    PolicyResponseDTO activatePolicy(Long policyId);

    PolicyResponseDTO cancelPolicy(Long policyId, PolicyCancelRequestDTO request);

    PolicyDetailsResponseDTO getPolicyDetails(Long policyId);

    Page<PolicyResponseDTO> listPolicies(Long clientId, Long brokerId, PolicyStatus status, LocalDate startDate, LocalDate endDate, Pageable pageable);
}
