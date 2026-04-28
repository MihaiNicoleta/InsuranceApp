package org.example.insuranceapp.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.insuranceapp.domain.enums.PolicyStatus;
import org.example.insuranceapp.service.IPolicyService;
import org.example.insuranceapp.web.dto.policy.PolicyCancelRequestDTO;
import org.example.insuranceapp.web.dto.policy.PolicyCreateRequestDTO;
import org.example.insuranceapp.web.dto.policy.PolicyDetailsResponseDTO;
import org.example.insuranceapp.web.dto.policy.PolicyResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/brokers/policies")
@RequiredArgsConstructor
public class PolicyController {

    private final IPolicyService policyService;

    @GetMapping
    public ResponseEntity<Page<PolicyResponseDTO>> listPolicies(
            @RequestParam(required = false) Long clientId,
            @RequestParam(required = false) Long brokerId,
            @RequestParam(required = false) PolicyStatus status,
            @RequestParam(required = false) LocalDate startDate,
            @RequestParam(required = false) LocalDate endDate,
            @PageableDefault(size = 20, sort = "id") Pageable pageable
    ) {
        return ResponseEntity.ok(policyService.listPolicies(clientId, brokerId, status, startDate, endDate, pageable));
    }

    @GetMapping("/{policyId}")
    public ResponseEntity<PolicyDetailsResponseDTO> getPolicyDetails(@PathVariable Long policyId) {
        return ResponseEntity.ok(policyService.getPolicyDetails(policyId));
    }

    @PostMapping
    public ResponseEntity<PolicyResponseDTO> createDraft(@Valid @RequestBody PolicyCreateRequestDTO request) {
        PolicyResponseDTO created = policyService.createDraftPolicy(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PostMapping("/{policyId}/activate")
    public ResponseEntity<PolicyResponseDTO> activate(@PathVariable Long policyId) {
        return ResponseEntity.ok(policyService.activatePolicy(policyId));
    }

    @PostMapping("/{policyId}/cancel")
    public ResponseEntity<PolicyResponseDTO> cancel(
            @PathVariable Long policyId,
            @Valid @RequestBody PolicyCancelRequestDTO request
    ) {
        return ResponseEntity.ok(policyService.cancelPolicy(policyId, request));
    }
}
