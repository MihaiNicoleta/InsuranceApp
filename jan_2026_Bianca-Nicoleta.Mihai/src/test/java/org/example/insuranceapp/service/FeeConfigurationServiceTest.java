package org.example.insuranceapp.service;

import org.example.insuranceapp.domain.configuration.FeeConfiguration;
import org.example.insuranceapp.domain.enums.FeeType;
import org.example.insuranceapp.error.BusinessException;
import org.example.insuranceapp.mapper.FeeConfigurationMapper;
import org.example.insuranceapp.repository.configuration.FeeConfigurationRepository;
import org.example.insuranceapp.service.impl.FeeConfigurationService;
import org.example.insuranceapp.web.dto.configuration.FeeConfigurationRequestDTO;
import org.example.insuranceapp.web.dto.configuration.FeeConfigurationResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FeeConfigurationServiceTest {

    @Mock
    private FeeConfigurationRepository feeRepository;

    @Mock
    private FeeConfigurationMapper feeMapper;

    @InjectMocks
    private FeeConfigurationService feeService;

    private FeeConfigurationRequestDTO adminFeeRequest;
    private FeeConfigurationRequestDTO riskRequest;
    private FeeConfiguration entity;
    private FeeConfigurationResponseDTO response;

    @BeforeEach
    void setUp() {
        adminFeeRequest = new FeeConfigurationRequestDTO(
                " Admin fee ",
                FeeType.ADMIN_FEE,
                new BigDecimal("1.5000"),
                LocalDate.of(2026, 2, 1),
                null,
                true
        );

        riskRequest = new FeeConfigurationRequestDTO(
                "FLOOD_ZONE",
                FeeType.RISK_ADJUSTMENT,
                new BigDecimal("2.0000"),
                LocalDate.of(2026, 2, 1),
                null,
                true
        );

        entity = new FeeConfiguration();
        entity.setId(10L);

        response = new FeeConfigurationResponseDTO(
                10L, "Admin fee", FeeType.ADMIN_FEE,
                new BigDecimal("1.5000"),
                LocalDate.of(2026, 2, 1),
                null,
                true
        );
    }

    @Tag("list")
    @Test
    void listFees_shouldReturnPage() {
        PageImpl<FeeConfiguration> page = new PageImpl<>(List.of(entity), PageRequest.of(0, 20), 1);
        when(feeRepository.findAll(any(PageRequest.class))).thenReturn(page);
        when(feeMapper.toDto(entity)).thenReturn(response);

        Page<FeeConfigurationResponseDTO> result = feeService.listFees(PageRequest.of(0, 20));

        assertEquals(1, result.getTotalElements());
        verify(feeRepository).findAll(any(PageRequest.class));
        verify(feeMapper).toDto(entity);
        verifyNoMoreInteractions(feeRepository, feeMapper);
    }

    // ================= CREATE =================

    @Tag("create")
    @Tag("happy-path")
    @Test
    void createFee_shouldCreate_whenNoOverlap_andValidPeriod() {
        when(feeRepository.countOverlappingActiveByType(eq(FeeType.ADMIN_FEE), any(), any(), isNull()))
                .thenReturn(0L);

        FeeConfiguration mapped = new FeeConfiguration();
        when(feeMapper.toEntity(any(FeeConfigurationRequestDTO.class))).thenReturn(mapped);
        when(feeRepository.save(mapped)).thenReturn(entity);
        when(feeMapper.toDto(entity)).thenReturn(response);

        FeeConfigurationResponseDTO result = feeService.createFee(adminFeeRequest);

        assertNotNull(result);
        verify(feeRepository).countOverlappingActiveByType(eq(FeeType.ADMIN_FEE), any(), any(), isNull());
        verify(feeMapper).toEntity(any(FeeConfigurationRequestDTO.class));
        verify(feeRepository).save(mapped);
        verify(feeMapper).toDto(entity);
        verifyNoMoreInteractions(feeRepository, feeMapper);
    }

    @Tag("create")
    @Tag("validation")
    @Test
    void createFee_shouldThrow_whenEffectiveToBeforeFrom() {
        FeeConfigurationRequestDTO bad = new FeeConfigurationRequestDTO(
                "Admin fee",
                FeeType.ADMIN_FEE,
                new BigDecimal("1.5000"),
                LocalDate.of(2026, 2, 10),
                LocalDate.of(2026, 2, 1),
                true
        );

        assertThrows(BusinessException.class, () -> feeService.createFee(bad));
        verifyNoInteractions(feeRepository, feeMapper);
    }

    @Tag("create")
    @Test
    void createFee_shouldUseProvidedToDate_whenEffectiveToNotNull() {
        FeeConfigurationRequestDTO withTo = new FeeConfigurationRequestDTO(
                "Admin fee",
                FeeType.ADMIN_FEE,
                new BigDecimal("1.5000"),
                LocalDate.of(2026, 2, 1),
                LocalDate.of(2026, 12, 31),
                true
        );

        when(feeRepository.countOverlappingActiveByType(
                eq(FeeType.ADMIN_FEE),
                eq(LocalDate.of(2026, 2, 1)),
                eq(LocalDate.of(2026, 12, 31)),
                isNull()
        )).thenReturn(0L);

        FeeConfiguration mapped = new FeeConfiguration();
        when(feeMapper.toEntity(any())).thenReturn(mapped);
        when(feeRepository.save(mapped)).thenReturn(entity);
        when(feeMapper.toDto(entity)).thenReturn(response);

        feeService.createFee(withTo);

        verify(feeRepository).countOverlappingActiveByType(
                eq(FeeType.ADMIN_FEE),
                eq(LocalDate.of(2026, 2, 1)),
                eq(LocalDate.of(2026, 12, 31)),
                isNull()
        );
    }

    @Tag("create")
    @Tag("validation")
    @Test
    void createFee_shouldThrow_whenGlobalFeeOverlaps() {
        when(feeRepository.countOverlappingActiveByType(eq(FeeType.ADMIN_FEE), any(), any(), isNull()))
                .thenReturn(1L);

        assertThrows(BusinessException.class, () -> feeService.createFee(adminFeeRequest));

        verify(feeRepository).countOverlappingActiveByType(eq(FeeType.ADMIN_FEE), any(), any(), isNull());
        verifyNoInteractions(feeMapper);
        verifyNoMoreInteractions(feeRepository);
    }

    @Tag("create")
    @Tag("validation")
    @Test
    void createFee_shouldThrow_whenRiskAdjustmentNameInvalid() {
        FeeConfigurationRequestDTO badRisk = new FeeConfigurationRequestDTO(
                "not_a_risk",
                FeeType.RISK_ADJUSTMENT,
                new BigDecimal("2.0000"),
                LocalDate.of(2026, 2, 1),
                null,
                true
        );

        assertThrows(BusinessException.class, () -> feeService.createFee(badRisk));
        verifyNoInteractions(feeRepository, feeMapper);
    }

    @Tag("create")
    @Tag("validation")
    @Test
    void createFee_shouldThrow_whenRiskAdjustmentNameNull() {
        FeeConfigurationRequestDTO bad = new FeeConfigurationRequestDTO(
                null,
                FeeType.RISK_ADJUSTMENT,
                new BigDecimal("2.0000"),
                LocalDate.of(2026, 2, 1),
                null,
                true
        );

        assertThrows(BusinessException.class, () -> feeService.createFee(bad));
        verifyNoInteractions(feeRepository, feeMapper);
    }

    @Tag("create")
    @Tag("validation")
    @Test
    void createFee_shouldThrow_whenRiskAdjustmentNameBlank() {
        FeeConfigurationRequestDTO bad = new FeeConfigurationRequestDTO(
                "   ",
                FeeType.RISK_ADJUSTMENT,
                new BigDecimal("2.0000"),
                LocalDate.of(2026, 2, 1),
                null,
                true
        );

        assertThrows(BusinessException.class, () -> feeService.createFee(bad));
        verifyNoInteractions(feeRepository, feeMapper);
    }

    @Tag("create")
    @Test
    void createFee_shouldUseOpenEndedToDate_whenEffectiveToNull() {
        FeeConfigurationRequestDTO openEnded = new FeeConfigurationRequestDTO(
                "Admin fee",
                FeeType.ADMIN_FEE,
                new BigDecimal("1.5000"),
                LocalDate.of(2026, 2, 1),
                null,
                true
        );

        when(feeRepository.countOverlappingActiveByType(
                eq(FeeType.ADMIN_FEE),
                eq(LocalDate.of(2026, 2, 1)),
                eq(LocalDate.of(9999, 12, 31)),
                isNull()
        )).thenReturn(0L);

        FeeConfiguration mapped = new FeeConfiguration();
        when(feeMapper.toEntity(any())).thenReturn(mapped);
        when(feeRepository.save(mapped)).thenReturn(entity);
        when(feeMapper.toDto(entity)).thenReturn(response);

        feeService.createFee(openEnded);

        verify(feeRepository).countOverlappingActiveByType(
                eq(FeeType.ADMIN_FEE),
                eq(LocalDate.of(2026, 2, 1)),
                eq(LocalDate.of(9999, 12, 31)),
                isNull()
        );
    }

    @Tag("create")
    @Tag("happy-path")
    @Test
    void createFee_shouldCreate_whenRiskAdjustmentValid_andNoOverlapByTypeAndName() {
        when(feeRepository.countOverlappingActiveByTypeAndName(eq(FeeType.RISK_ADJUSTMENT), eq("FLOOD_ZONE"), any(), any(), isNull()))
                .thenReturn(0L);

        FeeConfiguration mapped = new FeeConfiguration();
        when(feeMapper.toEntity(any(FeeConfigurationRequestDTO.class))).thenReturn(mapped);
        when(feeRepository.save(mapped)).thenReturn(entity);
        when(feeMapper.toDto(entity)).thenReturn(response);

        FeeConfigurationResponseDTO result = feeService.createFee(riskRequest);

        assertNotNull(result);

        verify(feeRepository).countOverlappingActiveByTypeAndName(eq(FeeType.RISK_ADJUSTMENT), eq("FLOOD_ZONE"), any(), any(), isNull());
        verify(feeMapper).toEntity(any(FeeConfigurationRequestDTO.class));
        verify(feeRepository).save(mapped);
        verify(feeMapper).toDto(entity);
        verifyNoMoreInteractions(feeRepository, feeMapper);
    }

    @Tag("create")
    @Test
    void createFee_shouldPass_whenEffectiveToAfterFrom() {
        FeeConfigurationRequestDTO ok = new FeeConfigurationRequestDTO(
                "Admin fee",
                FeeType.ADMIN_FEE,
                new BigDecimal("1.5000"),
                LocalDate.of(2026, 2, 1),
                LocalDate.of(2026, 3, 1), // to AFTER from
                true
        );

        when(feeRepository.countOverlappingActiveByType(eq(FeeType.ADMIN_FEE), any(), any(), isNull()))
                .thenReturn(0L);

        FeeConfiguration mapped = new FeeConfiguration();
        when(feeMapper.toEntity(any())).thenReturn(mapped);
        when(feeRepository.save(mapped)).thenReturn(entity);
        when(feeMapper.toDto(entity)).thenReturn(response);

        FeeConfigurationResponseDTO res = feeService.createFee(ok);

        assertNotNull(res);
    }

    // ================= UPDATE =================

    @Tag("update")
    @Tag("happy-path")
    @Test
    void updateFee_shouldUpdate_whenFound_andNoOverlap() {
        when(feeRepository.findById(10L)).thenReturn(Optional.of(entity));
        when(feeRepository.countOverlappingActiveByType(eq(FeeType.ADMIN_FEE), any(), any(), eq(10L)))
                .thenReturn(0L);

        when(feeRepository.save(entity)).thenReturn(entity);
        when(feeMapper.toDto(entity)).thenReturn(response);

        FeeConfigurationResponseDTO result = feeService.updateFee(10L, adminFeeRequest);

        assertNotNull(result);

        verify(feeRepository).findById(10L);
        verify(feeRepository).countOverlappingActiveByType(eq(FeeType.ADMIN_FEE), any(), any(), eq(10L));
        verify(feeRepository).save(entity);
        verify(feeMapper).toDto(entity);
        verifyNoMoreInteractions(feeRepository, feeMapper);
    }

    @Tag("update")
    @Test
    void updateFee_shouldTrimName_whenRiskAdjustment() {
        FeeConfigurationRequestDTO riskWithSpaces = new FeeConfigurationRequestDTO(
                "  FLOOD_ZONE  ",
                FeeType.RISK_ADJUSTMENT,
                new BigDecimal("2.0000"),
                LocalDate.of(2026, 2, 1),
                null,
                true
        );

        when(feeRepository.findById(10L)).thenReturn(Optional.of(entity));

        when(feeRepository.countOverlappingActiveByTypeAndName(
                eq(FeeType.RISK_ADJUSTMENT),
                eq("FLOOD_ZONE"),
                any(),
                any(),
                eq(10L)
        )).thenReturn(0L);

        when(feeRepository.save(entity)).thenReturn(entity);
        when(feeMapper.toDto(entity)).thenReturn(response);

        feeService.updateFee(10L, riskWithSpaces);

        verify(feeRepository).countOverlappingActiveByTypeAndName(
                eq(FeeType.RISK_ADJUSTMENT),
                eq("FLOOD_ZONE"),
                any(),
                any(),
                eq(10L)
        );
    }


    @Tag("update")
    @Tag("validation")
    @Test
    void updateFee_shouldThrow_whenNotFound() {
        when(feeRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(BusinessException.class, () -> feeService.updateFee(999L, adminFeeRequest));

        verify(feeRepository).findById(999L);
        verifyNoInteractions(feeMapper);
        verifyNoMoreInteractions(feeRepository);
    }

    @Tag("update")
    @Tag("validation")
    @Test
    void updateFee_shouldThrow_whenOverlapDetected() {
        when(feeRepository.findById(10L)).thenReturn(Optional.of(entity));
        when(feeRepository.countOverlappingActiveByType(eq(FeeType.ADMIN_FEE), any(), any(), eq(10L)))
                .thenReturn(2L);

        assertThrows(BusinessException.class, () -> feeService.updateFee(10L, adminFeeRequest));

        verify(feeRepository).findById(10L);
        verify(feeRepository).countOverlappingActiveByType(eq(FeeType.ADMIN_FEE), any(), any(), eq(10L));
        verifyNoInteractions(feeMapper);
        verifyNoMoreInteractions(feeRepository);
    }

    @Tag("update")
    @Tag("happy-path")
    @Test
    void updateFee_shouldSkipOverlapCheck_whenInactive() {
        FeeConfigurationRequestDTO inactive = new FeeConfigurationRequestDTO(
                "Admin fee",
                FeeType.ADMIN_FEE,
                new BigDecimal("1.5000"),
                LocalDate.of(2026, 2, 1),
                null,
                false
        );

        when(feeRepository.findById(10L)).thenReturn(Optional.of(entity));
        when(feeRepository.save(entity)).thenReturn(entity);
        when(feeMapper.toDto(entity)).thenReturn(response);

        FeeConfigurationResponseDTO result = feeService.updateFee(10L, inactive);

        assertNotNull(result);

        verify(feeRepository).findById(10L);
        verify(feeRepository).save(entity);
        verify(feeMapper).toDto(entity);

        verifyNoMoreInteractions(feeRepository, feeMapper);
    }
}
