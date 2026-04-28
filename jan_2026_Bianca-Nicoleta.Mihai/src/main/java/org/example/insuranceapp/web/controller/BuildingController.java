package org.example.insuranceapp.web.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.insuranceapp.service.IBuildingService;
import org.example.insuranceapp.web.dto.building.BuildingRequestDTO;
import org.example.insuranceapp.web.dto.building.BuildingResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/brokers")
@RequiredArgsConstructor
public class BuildingController {

    private final IBuildingService buildingService;

    @GetMapping("/clients/{clientId}/buildings")
    public ResponseEntity<Page<BuildingResponseDTO>> getBuildingsForClient(@PathVariable Long clientId, @PageableDefault(size = 20, sort = "id") Pageable pageable) {
        return ResponseEntity.ok(buildingService.getBuildingsForClient(clientId, pageable));
    }

    @GetMapping("/buildings/{buildingId}")
    public ResponseEntity<BuildingResponseDTO> getBuildingDetails(@PathVariable Long buildingId) {
        return ResponseEntity.ok(buildingService.getBuilding(buildingId));
    }

    @PostMapping("/clients/{clientId}/buildings")
    public ResponseEntity<BuildingResponseDTO> createBuilding(@PathVariable Long clientId, @Valid @RequestBody BuildingRequestDTO request) {
        BuildingResponseDTO created = buildingService.createBuilding(clientId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/buildings/{buildingId}")
    public ResponseEntity<BuildingResponseDTO> updateBuilding(@PathVariable Long buildingId, @Valid @RequestBody BuildingRequestDTO request) {
        BuildingResponseDTO updated = buildingService.updateBuilding(buildingId, request);
        return ResponseEntity.ok(updated);
    }
}
