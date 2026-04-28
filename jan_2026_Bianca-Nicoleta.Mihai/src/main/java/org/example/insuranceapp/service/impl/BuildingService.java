package org.example.insuranceapp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.insuranceapp.domain.building.Building;
import org.example.insuranceapp.domain.geography.City;
import org.example.insuranceapp.domain.client.Client;
import org.example.insuranceapp.error.BusinessException;
import org.example.insuranceapp.error.ErrorCode;
import org.example.insuranceapp.error.ErrorModel;
import org.example.insuranceapp.mapper.BuildingMapper;
import org.example.insuranceapp.repository.building.BuildingRepository;
import org.example.insuranceapp.repository.geography.CityRepository;
import org.example.insuranceapp.repository.client.ClientRepository;
import org.example.insuranceapp.service.IBuildingService;
import org.example.insuranceapp.web.dto.building.BuildingRequestDTO;
import org.example.insuranceapp.web.dto.building.BuildingResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class BuildingService implements IBuildingService {

    private final BuildingRepository buildingRepository;
    private final ClientRepository clientRepository;
    private final CityRepository cityRepository;
    private final BuildingMapper buildingMapper;

    // =========================================================
    // CREATE
    // =========================================================
    @Override
    public BuildingResponseDTO createBuilding(Long clientId, BuildingRequestDTO request) {
        ValidatedForCreate validated = validateAndFetchForCreate(clientId, request);

        Building building = buildingMapper.toEntity(
                request,
                validated.owner(),
                validated.city()
        );

        Building saved = buildingRepository.save(building);
        log.info("Building created: id={}, ownerClientId={}, cityId={}, insuredValue={}",
                saved.getId(),
                saved.getOwner().getId(),
                saved.getCity().getId(),
                saved.getInsuredValue()
        );
        return buildingMapper.toDto(saved);
    }

    // =========================================================
    // UPDATE
    // =========================================================
    @Override
    public BuildingResponseDTO updateBuilding(Long buildingId, BuildingRequestDTO request) {
        Building existing = getBuildingEntity(buildingId);

        ValidatedForUpdate validated = validateAndFetchForUpdate(request);

        // owner NU se schimba
        existing.setCity(validated.city());
        applyDtoToEntity(request, existing);

        Building saved = buildingRepository.save(existing);
        log.info("Building updated: id={}, cityId={}, insuredValue={}",
                saved.getId(),
                saved.getCity().getId(),
                saved.getInsuredValue()
        );
        return buildingMapper.toDto(saved);
    }

    // =========================================================
    // GET DETAILS
    // =========================================================
    @Override
    @Transactional(readOnly = true)
    public BuildingResponseDTO getBuilding(Long buildingId) {
        Building building = buildingRepository.findWithGeographyById(buildingId)
                .orElseThrow(() -> new BusinessException(
                        List.of(new ErrorModel(ErrorCode.BUILDING_NOT_FOUND))
                ));

        return buildingMapper.toDto(building);
    }

    // =========================================================
    // LIST BY CLIENT
    // =========================================================
    @Override
    @Transactional(readOnly = true)
    public Page<BuildingResponseDTO> getBuildingsForClient(Long clientId, Pageable pageable) {
        if (!clientRepository.existsById(clientId)) {
            throw new BusinessException(
                    List.of(new ErrorModel(ErrorCode.CLIENT_NOT_FOUND))
            );
        }

        return buildingRepository.findByOwnerId(clientId, pageable)
                .map(buildingMapper::toDto);
    }

    // =========================================================
    // VALIDATION HELPERS
    // =========================================================

    private record ValidatedForCreate(Client owner, City city) {
    }

    private record ValidatedForUpdate(City city) {
    }

    private ValidatedForCreate validateAndFetchForCreate(Long clientId, BuildingRequestDTO request) {
        List<ErrorModel> errors = new ArrayList<>();

        Client owner = clientRepository.findById(clientId).orElse(null);
        if (owner == null) {
            errors.add(new ErrorModel(ErrorCode.CLIENT_NOT_FOUND));
        }

        City city = cityRepository.findWithGeographyById(request.cityId()).orElse(null);
        if (city == null) {
            errors.add(new ErrorModel(ErrorCode.CITY_NOT_FOUND));
        }

        if (!errors.isEmpty()) {
            throw new BusinessException(errors);
        }

        return new ValidatedForCreate(owner, city);
    }

    private ValidatedForUpdate validateAndFetchForUpdate(BuildingRequestDTO request) {
        List<ErrorModel> errors = new ArrayList<>();

        City city = cityRepository.findWithGeographyById(request.cityId()).orElse(null);
        if (city == null) {
            errors.add(new ErrorModel(ErrorCode.CITY_NOT_FOUND));
        }

        if (!errors.isEmpty()) {
            throw new BusinessException(errors);
        }

        return new ValidatedForUpdate(city);
    }

    private Building getBuildingEntity(Long buildingId) {
        return buildingRepository.findById(buildingId)
                .orElseThrow(() -> new BusinessException(
                        List.of(new ErrorModel(ErrorCode.BUILDING_NOT_FOUND))
                ));
    }

    private void applyDtoToEntity(BuildingRequestDTO dto, Building entity) {
        entity.setStreet(dto.street());
        entity.setNumber(dto.number());
        entity.setConstructionYear(dto.constructionYear());
        entity.setBuildingType(dto.buildingType());
        entity.setFloors(dto.floors() == null ? 0 : dto.floors());
        entity.setSurfaceArea(dto.surfaceArea());
        entity.setInsuredValue(dto.insuredValue());

        if (entity.getRiskIndicators() == null) {
            entity.setRiskIndicators(new HashSet<>());
        }
        entity.getRiskIndicators().clear();
        if (dto.riskIndicators() != null) {
            entity.getRiskIndicators().addAll(dto.riskIndicators());
        }
    }
}
