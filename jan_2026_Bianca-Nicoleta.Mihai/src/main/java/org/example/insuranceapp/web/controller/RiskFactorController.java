package org.example.insuranceapp.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.insuranceapp.service.IRiskFactorConfigurationService;
import org.example.insuranceapp.web.dto.configuration.RiskFactorConfigurationRequestDTO;
import org.example.insuranceapp.web.dto.configuration.RiskFactorConfigurationResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/risk-factors")
@RequiredArgsConstructor
public class RiskFactorController {

    private final IRiskFactorConfigurationService riskService;

    @GetMapping
    public ResponseEntity<Page<RiskFactorConfigurationResponseDTO>> listRiskFactors(
            @PageableDefault(size = 20, sort = "id") Pageable pageable
    ) {
        return ResponseEntity.ok(riskService.listRiskFactors(pageable));
    }

    @PostMapping
    public ResponseEntity<RiskFactorConfigurationResponseDTO> createRiskFactor(
            @Valid @RequestBody RiskFactorConfigurationRequestDTO request
    ) {
        RiskFactorConfigurationResponseDTO created = riskService.createRiskFactor(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<RiskFactorConfigurationResponseDTO> updateRiskFactor(
            @PathVariable Long id,
            @Valid @RequestBody RiskFactorConfigurationRequestDTO request
    ) {
        return ResponseEntity.ok(riskService.updateRiskFactor(id, request));
    }
}
