package org.example.insuranceapp.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.insuranceapp.service.IFeeConfigurationService;
import org.example.insuranceapp.web.dto.configuration.FeeConfigurationRequestDTO;
import org.example.insuranceapp.web.dto.configuration.FeeConfigurationResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/fees")
@RequiredArgsConstructor
public class FeeController {

    private final IFeeConfigurationService feeService;

    @GetMapping
    public ResponseEntity<Page<FeeConfigurationResponseDTO>> listFees(
            @PageableDefault(size = 20, sort = "id") Pageable pageable
    ) {
        return ResponseEntity.ok(feeService.listFees(pageable));
    }

    @PostMapping
    public ResponseEntity<FeeConfigurationResponseDTO> createFee(@Valid @RequestBody FeeConfigurationRequestDTO request) {
        FeeConfigurationResponseDTO created = feeService.createFee(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<FeeConfigurationResponseDTO> updateFee(
            @PathVariable Long id,
            @Valid @RequestBody FeeConfigurationRequestDTO request
    ) {
        return ResponseEntity.ok(feeService.updateFee(id, request));
    }
}
