package org.example.insuranceapp.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.insuranceapp.service.IBrokerService;
import org.example.insuranceapp.web.dto.broker.BrokerCreateRequestDTO;
import org.example.insuranceapp.web.dto.broker.BrokerRequestDTO;
import org.example.insuranceapp.web.dto.broker.BrokerResponseDTO;
import org.example.insuranceapp.web.dto.broker.BrokerUpdateRequestDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/admin/brokers")
@RequiredArgsConstructor
public class BrokerController {

    private final IBrokerService brokerService;

    @GetMapping
    public ResponseEntity<Page<BrokerResponseDTO>> listBrokers(
            @PageableDefault(size = 20, sort = "id") Pageable pageable
    ) {
        return ResponseEntity.ok(brokerService.listBrokers(pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BrokerResponseDTO> getBroker(@PathVariable Long id) {
        return ResponseEntity.ok(brokerService.getBroker(id));
    }

    @PostMapping
    public ResponseEntity<BrokerResponseDTO> createBroker(
            @Valid @RequestBody BrokerCreateRequestDTO request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(brokerService.createBroker(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BrokerResponseDTO> updateBroker(
            @PathVariable Long id,
            @Valid @RequestBody BrokerUpdateRequestDTO request
    ) {
        return ResponseEntity.ok(brokerService.updateBroker(id, request));
    }

    @PostMapping("/{id}/activate")
    public ResponseEntity<BrokerResponseDTO> activateBroker(@PathVariable Long id) {
        return ResponseEntity.ok(brokerService.activateBroker(id));
    }

    @PostMapping("/{id}/deactivate")
    public ResponseEntity<BrokerResponseDTO> deactivateBroker(@PathVariable Long id) {
        return ResponseEntity.ok(brokerService.deactivateBroker(id));
    }
}
