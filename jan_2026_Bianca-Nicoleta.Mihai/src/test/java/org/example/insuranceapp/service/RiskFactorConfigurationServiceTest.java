package org.example.insuranceapp.service;

import org.example.insuranceapp.domain.configuration.RiskFactorConfiguration;
import org.example.insuranceapp.domain.enums.BuildingType;
import org.example.insuranceapp.domain.enums.RiskLevel;
import org.example.insuranceapp.error.BusinessException;
import org.example.insuranceapp.mapper.RiskFactorConfigurationMapper;
import org.example.insuranceapp.repository.configuration.RiskFactorConfigurationRepository;
import org.example.insuranceapp.repository.geography.CityRepository;
import org.example.insuranceapp.repository.geography.CountryRepository;
import org.example.insuranceapp.repository.geography.CountyRepository;
import org.example.insuranceapp.service.impl.RiskFactorConfigurationService;
import org.example.insuranceapp.web.dto.configuration.RiskFactorConfigurationRequestDTO;
import org.example.insuranceapp.web.dto.configuration.RiskFactorConfigurationResponseDTO;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RiskFactorConfigurationServiceTest {

    @Mock
    private RiskFactorConfigurationRepository riskRepo;

    @Mock
    private RiskFactorConfigurationMapper riskMapper;

    @Mock
    private CountryRepository countryRepository;

    @Mock
    private CountyRepository countyRepository;

    @Mock
    private CityRepository cityRepository;

    @InjectMocks
    private RiskFactorConfigurationService service;

    // ================= helpers =================

    private RiskFactorConfigurationRequestDTO reqCountry(Long refId) {
        return new RiskFactorConfigurationRequestDTO(
                RiskLevel.COUNTRY,
                refId,
                null,
                new BigDecimal("1.2500"),
                true
        );
    }

    private RiskFactorConfigurationRequestDTO reqCity(Long refId) {
        return new RiskFactorConfigurationRequestDTO(
                RiskLevel.CITY,
                refId,
                null,
                new BigDecimal("0.7500"),
                true
        );
    }

    private RiskFactorConfigurationRequestDTO reqBuildingType(BuildingType bt) {
        return new RiskFactorConfigurationRequestDTO(
                RiskLevel.BUILDING_TYPE,
                null,
                bt,
                new BigDecimal("2.0000"),
                true
        );
    }

    private RiskFactorConfiguration entity(Long id, RiskFactorConfigurationRequestDTO req) {
        RiskFactorConfiguration e = new RiskFactorConfiguration();
        e.setId(id);
        e.setLevel(req.level());
        e.setReferenceId(req.referenceId());
        e.setBuildingType(req.buildingType());
        e.setAdjustmentPercentage(req.adjustmentPercentage());
        e.setActive(req.active());
        return e;
    }

    private RiskFactorConfigurationResponseDTO dto(Long id, RiskFactorConfigurationRequestDTO req) {
        return new RiskFactorConfigurationResponseDTO(
                id,
                req.level(),
                req.referenceId(),
                req.buildingType(),
                req.adjustmentPercentage(),
                req.active()
        );
    }

    // ================= LIST =================

    @Tag("get")
    @Test
    void listRiskFactors_shouldReturnPage() {
        RiskFactorConfigurationRequestDTO req = reqCountry(1L);
        RiskFactorConfiguration e = entity(10L, req);

        Page<RiskFactorConfiguration> page = new PageImpl<>(List.of(e), PageRequest.of(0, 20), 1);

        when(riskRepo.findAll(any(Pageable.class))).thenReturn(page);
        when(riskMapper.toDto(e)).thenReturn(dto(10L, req));

        Page<RiskFactorConfigurationResponseDTO> result = service.listRiskFactors(PageRequest.of(0, 20));

        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(10L, result.getContent().get(0).id());

        verify(riskRepo).findAll(any(Pageable.class));
        verify(riskMapper).toDto(e);
        verifyNoMoreInteractions(riskRepo, riskMapper);
        verifyNoInteractions(countryRepository, countyRepository, cityRepository);
    }

    // ================= CREATE =================

    @Tag("create")
    @Tag("happy-path")
    @Test
    void createRiskFactor_shouldCreate_whenCountryReferenceExists() {
        RiskFactorConfigurationRequestDTO req = reqCountry(1L);
        RiskFactorConfiguration e = entity(10L, req);
        RiskFactorConfigurationResponseDTO resp = dto(10L, req);

        when(countryRepository.existsById(1L)).thenReturn(true);
        when(riskMapper.toEntity(req)).thenReturn(e);
        when(riskRepo.save(e)).thenReturn(e);
        when(riskMapper.toDto(e)).thenReturn(resp);

        RiskFactorConfigurationResponseDTO result = service.createRiskFactor(req);

        assertNotNull(result);
        assertEquals(10L, result.id());
        assertEquals(RiskLevel.COUNTRY, result.level());
        assertEquals(1L, result.referenceId());

        verify(countryRepository).existsById(1L);
        verify(riskMapper).toEntity(req);
        verify(riskRepo).save(e);
        verify(riskMapper).toDto(e);
        verifyNoMoreInteractions(countryRepository, riskMapper, riskRepo);
        verifyNoInteractions(countyRepository, cityRepository);
    }

    @Tag("create")
    @Tag("happy-path")
    @Test
    void createRiskFactor_shouldCreate_whenBuildingTypeTargetValid() {
        RiskFactorConfigurationRequestDTO req = reqBuildingType(BuildingType.RESIDENTIAL);
        RiskFactorConfiguration e = entity(11L, req);
        RiskFactorConfigurationResponseDTO resp = dto(11L, req);

        when(riskMapper.toEntity(req)).thenReturn(e);
        when(riskRepo.save(e)).thenReturn(e);
        when(riskMapper.toDto(e)).thenReturn(resp);

        RiskFactorConfigurationResponseDTO result = service.createRiskFactor(req);

        assertNotNull(result);
        assertEquals(11L, result.id());
        assertEquals(RiskLevel.BUILDING_TYPE, result.level());
        assertEquals(BuildingType.RESIDENTIAL, result.buildingType());
        assertNull(result.referenceId());

        // IMPORTANT: for BUILDING_TYPE don't call repositories existsById
        verifyNoInteractions(countryRepository, countyRepository, cityRepository);

        verify(riskMapper).toEntity(req);
        verify(riskRepo).save(e);
        verify(riskMapper).toDto(e);
        verifyNoMoreInteractions(riskMapper, riskRepo);
    }

    @Tag("create")
    @Test
    void createRiskFactor_shouldCreate_whenCountyReferenceExists() {
        RiskFactorConfigurationRequestDTO req = new RiskFactorConfigurationRequestDTO(
                RiskLevel.COUNTY, 5L, null, new BigDecimal("1.2500"), true
        );

        RiskFactorConfiguration e = entity(10L, req);
        RiskFactorConfigurationResponseDTO resp = dto(10L, req);

        when(countyRepository.existsById(5L)).thenReturn(true);
        when(riskMapper.toEntity(req)).thenReturn(e);
        when(riskRepo.save(e)).thenReturn(e);
        when(riskMapper.toDto(e)).thenReturn(resp);

        RiskFactorConfigurationResponseDTO result = service.createRiskFactor(req);

        assertNotNull(result);
        assertEquals(RiskLevel.COUNTY, result.level());
        assertEquals(5L, result.referenceId());

        verify(countyRepository).existsById(5L);
        verifyNoInteractions(countryRepository, cityRepository);
    }

    @Tag("create")
    @Test
    void createRiskFactor_shouldThrow_whenCountyReferenceNotFound() {
        RiskFactorConfigurationRequestDTO req = new RiskFactorConfigurationRequestDTO(
                RiskLevel.COUNTY, 5L, null, new BigDecimal("1.2500"), true
        );

        when(countyRepository.existsById(5L)).thenReturn(false);

        assertThrows(BusinessException.class, () -> service.createRiskFactor(req));

        verify(countyRepository).existsById(5L);
        verifyNoInteractions(riskRepo, riskMapper);
        verifyNoInteractions(countryRepository, cityRepository);
    }


    // ================= CREATE validation =================

    @Tag("create")
    @Tag("validation")
    @Test
    void createRiskFactor_shouldThrow_whenBuildingTypeMissing() {
        // level is BUILDING_TYPE but buildingType null -> INVALID_RISK_FACTOR_TARGET
        RiskFactorConfigurationRequestDTO req = new RiskFactorConfigurationRequestDTO(
                RiskLevel.BUILDING_TYPE,
                null,
                null,
                new BigDecimal("2.0000"),
                true
        );

        assertThrows(BusinessException.class, () -> service.createRiskFactor(req));

        verifyNoInteractions(riskRepo, riskMapper, countryRepository, countyRepository, cityRepository);
    }

    @Tag("create")
    @Tag("validation")
    @Test
    void createRiskFactor_shouldThrow_whenBuildingTypeHasReferenceIdToo() {
        RiskFactorConfigurationRequestDTO req = new RiskFactorConfigurationRequestDTO(
                RiskLevel.BUILDING_TYPE,
                123L, // invalid
                BuildingType.RESIDENTIAL,
                new BigDecimal("2.0000"),
                true
        );

        assertThrows(BusinessException.class, () -> service.createRiskFactor(req));
        verifyNoInteractions(riskRepo, riskMapper, countryRepository, countyRepository, cityRepository);
    }

    @Tag("create")
    @Tag("validation")
    @Test
    void createRiskFactor_shouldThrow_whenCountryMissingReferenceId() {
        RiskFactorConfigurationRequestDTO req = new RiskFactorConfigurationRequestDTO(
                RiskLevel.COUNTRY,
                null, // invalid
                null,
                new BigDecimal("1.2500"),
                true
        );

        assertThrows(BusinessException.class, () -> service.createRiskFactor(req));
        verifyNoInteractions(riskRepo, riskMapper, countryRepository, countyRepository, cityRepository);
    }

    @Tag("create")
    @Tag("validation")
    @Test
    void createRiskFactor_shouldThrow_whenCountryHasBuildingTypeToo() {
        RiskFactorConfigurationRequestDTO req = new RiskFactorConfigurationRequestDTO(
                RiskLevel.COUNTRY,
                1L,
                BuildingType.RESIDENTIAL, // invalid
                new BigDecimal("1.2500"),
                true
        );

        assertThrows(BusinessException.class, () -> service.createRiskFactor(req));
        verifyNoInteractions(riskRepo, riskMapper, countryRepository, countyRepository, cityRepository);
    }

    @Tag("create")
    @Tag("validation")
    @Test
    void createRiskFactor_shouldThrow_whenReferenceNotFound() {
        RiskFactorConfigurationRequestDTO req = reqCity(10L);

        when(cityRepository.existsById(10L)).thenReturn(false);

        assertThrows(BusinessException.class, () -> service.createRiskFactor(req));

        verify(cityRepository).existsById(10L);
        verifyNoInteractions(riskRepo, riskMapper);
        verifyNoInteractions(countryRepository, countyRepository);
    }

    // ================= UPDATE =================

    @Tag("update")
    @Tag("happy-path")
    @Test
    void updateRiskFactor_shouldUpdate_whenFoundAndValid() {
        RiskFactorConfigurationRequestDTO req = reqCountry(1L);
        RiskFactorConfiguration existing = entity(10L, reqCity(10L)); // old state
        RiskFactorConfigurationResponseDTO resp = dto(10L, req);

        when(riskRepo.findById(10L)).thenReturn(Optional.of(existing));
        when(countryRepository.existsById(1L)).thenReturn(true);

        when(riskRepo.save(existing)).thenReturn(existing);
        when(riskMapper.toDto(existing)).thenReturn(resp);

        RiskFactorConfigurationResponseDTO result = service.updateRiskFactor(10L, req);

        assertNotNull(result);
        assertEquals(10L, result.id());
        assertEquals(RiskLevel.COUNTRY, existing.getLevel());
        assertEquals(1L, existing.getReferenceId());
        assertNull(existing.getBuildingType());
        assertEquals(new BigDecimal("1.2500"), existing.getAdjustmentPercentage());
        assertTrue(existing.isActive());

        verify(riskRepo).findById(10L);
        verify(countryRepository).existsById(1L);
        verify(riskRepo).save(existing);
        verify(riskMapper).toDto(existing);
        verifyNoMoreInteractions(riskRepo, riskMapper, countryRepository);
        verifyNoInteractions(countyRepository, cityRepository);
    }

    @Tag("update")
    @Tag("validation")
    @Test
    void updateRiskFactor_shouldThrow_whenNotFound() {
        when(riskRepo.findById(999L)).thenReturn(Optional.empty());

        RiskFactorConfigurationRequestDTO req = reqCountry(1L);
        assertThrows(BusinessException.class, () -> service.updateRiskFactor(999L, req));

        verify(riskRepo).findById(999L);
        verifyNoMoreInteractions(riskRepo);
        verifyNoInteractions(riskMapper, countryRepository, countyRepository, cityRepository);
    }


    @Tag("update")
    @Tag("validation")
    @Test
    void updateRiskFactor_shouldThrow_whenTargetInvalid() {
        RiskFactorConfigurationRequestDTO invalid = new RiskFactorConfigurationRequestDTO(
                RiskLevel.CITY,
                10L,
                BuildingType.RESIDENTIAL, // invalid pt CITY
                new BigDecimal("0.5000"),
                true
        );

        RiskFactorConfiguration existing = new RiskFactorConfiguration();
        existing.setId(10L);

        when(riskRepo.findById(10L)).thenReturn(Optional.of(existing));

        assertThrows(BusinessException.class, () -> service.updateRiskFactor(10L, invalid));

        verify(riskRepo).findById(10L);
        verifyNoMoreInteractions(riskRepo);

        verifyNoInteractions(riskMapper);
        verifyNoInteractions(countryRepository, countyRepository, cityRepository);
    }

    @Tag("update")
    @Tag("validation")
    @Test
    void updateRiskFactor_shouldThrow_whenReferenceNotFound() {
        RiskFactorConfigurationRequestDTO req = new RiskFactorConfigurationRequestDTO(
                RiskLevel.CITY,
                10L,
                null,
                new BigDecimal("0.5000"),
                true
        );

        RiskFactorConfiguration existing = new RiskFactorConfiguration();
        existing.setId(10L);

        when(riskRepo.findById(10L)).thenReturn(Optional.of(existing));
        when(cityRepository.existsById(10L)).thenReturn(false);

        assertThrows(BusinessException.class, () -> service.updateRiskFactor(10L, req));

        verify(riskRepo).findById(10L);
        verify(cityRepository).existsById(10L);

        verifyNoMoreInteractions(riskRepo, cityRepository);
        verifyNoInteractions(riskMapper);
        verifyNoInteractions(countryRepository, countyRepository);
    }

}
