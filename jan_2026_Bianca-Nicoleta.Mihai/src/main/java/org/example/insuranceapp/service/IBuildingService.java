package org.example.insuranceapp.service;

import org.example.insuranceapp.web.dto.building.BuildingRequestDTO;
import org.example.insuranceapp.web.dto.building.BuildingResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface IBuildingService {
    BuildingResponseDTO createBuilding(Long clientId, BuildingRequestDTO request);

    BuildingResponseDTO updateBuilding(Long buildingId, BuildingRequestDTO request);

    BuildingResponseDTO getBuilding(Long buildingId);

    Page<BuildingResponseDTO> getBuildingsForClient(Long clientId, Pageable pageable);
}
