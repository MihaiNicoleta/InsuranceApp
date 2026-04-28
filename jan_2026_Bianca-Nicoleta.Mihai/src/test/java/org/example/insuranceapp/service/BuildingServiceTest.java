package org.example.insuranceapp.service;


import org.example.insuranceapp.domain.building.Building;
import org.example.insuranceapp.domain.geography.City;
import org.example.insuranceapp.domain.client.Client;
import org.example.insuranceapp.error.BusinessException;
import org.example.insuranceapp.mapper.BuildingMapper;
import org.example.insuranceapp.repository.building.BuildingRepository;
import org.example.insuranceapp.repository.geography.CityRepository;
import org.example.insuranceapp.repository.client.ClientRepository;
import org.example.insuranceapp.service.impl.BuildingService;
import org.example.insuranceapp.web.dto.building.BuildingRequestDTO;
import org.example.insuranceapp.web.dto.building.BuildingResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

import static org.example.insuranceapp.util.BuildingTestDataFactory.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BuildingServiceTest {

    @Mock
    private BuildingRepository buildingRepository;

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private CityRepository cityRepository;

    @Mock
    private BuildingMapper buildingMapper;

    @InjectMocks
    private BuildingService buildingService;

    private BuildingRequestDTO request;
    private BuildingResponseDTO responseDto;
    private Client client;
    private City city;
    private Building buildingEntity;

    @BeforeEach
    void setUp(TestInfo testInfo) {
        request = aValidBuildingRequest();
        responseDto = aBuildingResponse(10L, 1L);

        client = new Client();
        client.setId(1L);
        client.setName("Ion");

        city = new City();
        city.setId(10L);
        city.setName("Cluj-Napoca");

        buildingEntity = aBuildingEntity(10L, client, city, request);

        if (testInfo.getTags().contains("create") && testInfo.getTags().contains("happy-path")) {
            mockCreateBuildingHappyPath();
        }
        if (testInfo.getTags().contains("update") && testInfo.getTags().contains("happy-path")) {
            mockUpdateBuildingHappyPath();
        }
    }

    private void mockCreateBuildingHappyPath() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(cityRepository.findWithGeographyById(10L)).thenReturn(Optional.of(city));
    }

    private void mockUpdateBuildingHappyPath() {
        when(buildingRepository.findById(10L)).thenReturn(Optional.of(buildingEntity));
        when(cityRepository.findWithGeographyById(10L)).thenReturn(Optional.of(city));
    }

    // ~~~~~~~~~~~~~~~~ CREATE ~~~~~~~~~~~~~~~~
    @Tag("create")
    @Tag("happy-path")
    @Test
    void createBuilding_shouldCreateAndReturnResponse() {
        // Arrange
        when(buildingMapper.toEntity(request, client, city)).thenReturn(buildingEntity);
        when(buildingRepository.save(buildingEntity)).thenReturn(buildingEntity);
        when(buildingMapper.toDto(buildingEntity)).thenReturn(responseDto);

        // Act
        BuildingResponseDTO result = buildingService.createBuilding(1L, request);

        // Assert
        assertNotNull(result);
        assertEquals(10L, result.id());
        assertEquals("Cluj-Napoca", result.cityName());

        verify(clientRepository).findById(1L);
        verify(cityRepository).findWithGeographyById(10L);
        verify(buildingMapper).toEntity(request, client, city);
        verify(buildingRepository).save(buildingEntity);
        verify(buildingMapper).toDto(buildingEntity);
        verifyNoMoreInteractions(clientRepository, cityRepository, buildingRepository, buildingMapper);
    }

    @Tag("create")
    @Tag("validation")
    @Test
    void createBuilding_shouldThrow_whenClientNotFound() {
        when(clientRepository.findById(1L)).thenReturn(Optional.empty());
        when(cityRepository.findWithGeographyById(10L)).thenReturn(Optional.of(city));

        assertThrows(BusinessException.class, () -> buildingService.createBuilding(1L, request));

        verify(clientRepository).findById(1L);
        verify(cityRepository).findWithGeographyById(10L);
        verifyNoInteractions(buildingMapper, buildingRepository);
    }

    @Tag("create")
    @Tag("validation")
    @Test
    void createBuilding_shouldThrow_whenCityNotFound() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(cityRepository.findWithGeographyById(10L)).thenReturn(Optional.empty());

        assertThrows(BusinessException.class, () -> buildingService.createBuilding(1L, request));

        verify(clientRepository).findById(1L);
        verify(cityRepository).findWithGeographyById(10L);
        verifyNoInteractions(buildingMapper, buildingRepository);
    }

    // ~~~~~~~~~~~~~~~~ UPDATE ~~~~~~~~~~~~~~~~
    @Tag("update")
    @Tag("happy-path")
    @Test
    void updateBuilding_shouldUpdateAndReturnResponse() {
        // Arrange
        when(buildingRepository.findById(10L)).thenReturn(Optional.of(buildingEntity));
        when(cityRepository.findWithGeographyById(10L)).thenReturn(Optional.of(city));

        when(buildingRepository.save(buildingEntity)).thenReturn(buildingEntity);
        when(buildingMapper.toDto(buildingEntity)).thenReturn(responseDto);

        // Act
        BuildingResponseDTO result = buildingService.updateBuilding(10L, request);

        // Assert
        assertNotNull(result);
        assertEquals(10L, result.id());

        verify(buildingRepository).findById(10L);
        verify(cityRepository).findWithGeographyById(10L);
        verify(buildingRepository).save(buildingEntity);
        verify(buildingMapper).toDto(buildingEntity);
        verifyNoMoreInteractions(buildingRepository, cityRepository, buildingMapper);
    }

    @Tag("update")
    @Tag("validation")
    @Test
    void updateBuilding_shouldThrow_whenBuildingNotFound() {
        when(buildingRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(BusinessException.class, () -> buildingService.updateBuilding(999L, request));

        verify(buildingRepository).findById(999L);
        verifyNoInteractions(buildingMapper, cityRepository);
        verifyNoMoreInteractions(buildingRepository);
    }

    @Tag("update")
    @Tag("validation")
    @Test
    void updateBuilding_shouldThrow_whenCityNotFound() {
        when(buildingRepository.findById(10L)).thenReturn(Optional.of(buildingEntity));
        when(cityRepository.findWithGeographyById(10L)).thenReturn(Optional.empty());

        assertThrows(BusinessException.class, () -> buildingService.updateBuilding(10L, request));

        verify(buildingRepository).findById(10L);
        verify(cityRepository).findWithGeographyById(10L);
        verifyNoInteractions(buildingMapper);
    }

    @Tag("update")
    @Test
    void updateBuilding_shouldSetFloorsToZero_andInitRiskIndicators_whenNull_andSkipAddAllWhenDtoRisksNull() {
        buildingEntity.setRiskIndicators(null);

        BuildingRequestDTO req = new BuildingRequestDTO(
                request.cityId(),
                request.street(),
                request.number(),
                request.constructionYear(),
                request.buildingType(),
                null,
                request.surfaceArea(),
                request.insuredValue(),
                null
        );

        when(buildingRepository.findById(10L)).thenReturn(Optional.of(buildingEntity));
        when(cityRepository.findWithGeographyById(req.cityId())).thenReturn(Optional.of(city));
        when(buildingRepository.save(buildingEntity)).thenReturn(buildingEntity);
        when(buildingMapper.toDto(buildingEntity)).thenReturn(responseDto);

        BuildingResponseDTO result = buildingService.updateBuilding(10L, req);

        assertNotNull(result);

        assertEquals(0, buildingEntity.getFloors());

        assertNotNull(buildingEntity.getRiskIndicators());
        assertTrue(buildingEntity.getRiskIndicators().isEmpty());
    }


    // ~~~~~~~~~~~~~~~~ GET DETAILS ~~~~~~~~~~~~~~~~
    @Tag("get")
    @Test
    void getBuilding_shouldReturnResponse() {
        when(buildingRepository.findWithGeographyById(10L)).thenReturn(Optional.of(buildingEntity));
        when(buildingMapper.toDto(buildingEntity)).thenReturn(responseDto);

        BuildingResponseDTO result = buildingService.getBuilding(10L);

        assertNotNull(result);
        assertEquals(10L, result.id());
        verify(buildingRepository).findWithGeographyById(10L);
        verify(buildingMapper).toDto(buildingEntity);
    }

    @Tag("get")
    @Test
    void getBuilding_shouldThrow_whenNotFound() {
        when(buildingRepository.findWithGeographyById(10L)).thenReturn(Optional.empty());

        assertThrows(BusinessException.class, () -> buildingService.getBuilding(10L));

        verify(buildingRepository).findWithGeographyById(10L);
        verifyNoInteractions(buildingMapper);
    }

    // ~~~~~~~~~~~~~~~~ LIST BY CLIENT ~~~~~~~~~~~~~~~~
    @Tag("get")
    @Test
    void getBuildingsForClient_shouldReturnPage() {
        // arrange
        Building entity = aBuildingEntity(10L, client, city, request);
        Page<Building> entityPage = new PageImpl<>(List.of(entity), PageRequest.of(0, 20), 1);

        when(clientRepository.existsById(1L)).thenReturn(true);
        when(buildingRepository.findByOwnerId(eq(1L), any(org.springframework.data.domain.Pageable.class)))
                .thenReturn(entityPage);
        when(buildingMapper.toDto(entity)).thenReturn(responseDto);

        // act
        Page<BuildingResponseDTO> result = buildingService.getBuildingsForClient(1L, PageRequest.of(0, 20));

        // assert
        assertEquals(1, result.getTotalElements());
        verify(clientRepository).existsById(1L);
        verify(buildingRepository).findByOwnerId(eq(1L), any(org.springframework.data.domain.Pageable.class));
        verify(buildingMapper).toDto(entity);
    }


    @Tag("get")
    @Test
    void getBuildingsForClient_shouldThrow_whenClientNotFound() {
        when(clientRepository.existsById(1L)).thenReturn(false);

        Pageable pageable = PageRequest.of(0, 20);

        assertThrows(BusinessException.class, () -> buildingService.getBuildingsForClient(1L, pageable));

        verify(clientRepository).existsById(1L);
        verifyNoInteractions(buildingRepository);
    }
}
