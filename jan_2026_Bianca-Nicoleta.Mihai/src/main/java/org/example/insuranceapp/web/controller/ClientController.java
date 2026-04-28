package org.example.insuranceapp.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.insuranceapp.service.IClientService;
import org.example.insuranceapp.web.dto.client.ClientIdentityPatchRequestDTO;
import org.example.insuranceapp.web.dto.client.ClientRequestDTO;
import org.example.insuranceapp.web.dto.client.ClientResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/brokers/clients")
@RequiredArgsConstructor
public class ClientController {

    private final IClientService clientService;

    @PostMapping
    public ResponseEntity<ClientResponseDTO> createClient(
            @Valid @RequestBody ClientRequestDTO request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(clientService.createClient(request));
    }

    @PutMapping("/{clientId}")
    public ResponseEntity<ClientResponseDTO> updateClient(
            @PathVariable Long clientId,
            @Valid @RequestBody ClientRequestDTO request
    ) {
        return ResponseEntity.ok(clientService.updateClient(clientId, request));
    }

    @GetMapping("/{clientId}")
    public ResponseEntity<ClientResponseDTO> getClient(@PathVariable Long clientId) {
        return ResponseEntity.ok(clientService.getClient(clientId));
    }

    @GetMapping
    public ResponseEntity<Page<ClientResponseDTO>> searchClients(
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String identifier,
            @PageableDefault(size = 20, sort = "name") Pageable pageable
    ) {
        return ResponseEntity.ok(
                clientService.searchClients(name, identifier, pageable)
        );
    }

    @PatchMapping("/{clientId}/identity")
    public ResponseEntity<ClientResponseDTO> patchIdentity(
            @PathVariable Long clientId,
            @Valid @RequestBody ClientIdentityPatchRequestDTO request,
            @RequestHeader(value = "X-Changed-By", required = false) String changedBy
    ) {
        return ResponseEntity.ok(clientService.patchIdentity(clientId, request, changedBy));
    }

}
