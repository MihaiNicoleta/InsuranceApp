package org.example.insuranceapp.service;

import org.example.insuranceapp.domain.Broker;
import org.example.insuranceapp.domain.enums.BrokerStatus;
import org.example.insuranceapp.error.BusinessException;
import org.example.insuranceapp.mapper.BrokerMapper;
import org.example.insuranceapp.repository.broker.BrokerRepository;
import org.example.insuranceapp.service.impl.BrokerService;
import org.example.insuranceapp.web.dto.broker.BrokerRequestDTO;
import org.example.insuranceapp.web.dto.broker.BrokerResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.TestInfo;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BrokerServiceTest {

    @Mock
    private BrokerRepository brokerRepository;

    @Mock
    private BrokerMapper brokerMapper;

    @InjectMocks
    private BrokerService brokerService;

    private BrokerRequestDTO requestRaw;
    private BrokerRequestDTO requestNormalized;

    private Broker brokerEntity;
    private BrokerResponseDTO responseDto;

    @BeforeEach
    void setUp(TestInfo testInfo) {
        requestRaw = new BrokerRequestDTO(
                " br-001 ",
                "  Broker One  ",
                "  broker@ex.com ",
                " 0712345678 ",
                BrokerStatus.ACTIVE,
                new BigDecimal("1.5000")
        );

        requestNormalized = new BrokerRequestDTO(
                "BR-001",
                "Broker One",
                "broker@ex.com",
                "0712345678",
                BrokerStatus.ACTIVE,
                new BigDecimal("1.5000")
        );

        brokerEntity = new Broker();
        brokerEntity.setId(10L);
        brokerEntity.setBrokerCode("BR-001");
        brokerEntity.setName("Broker One");
        brokerEntity.setEmail("broker@ex.com");
        brokerEntity.setPhone("0712345678");
        brokerEntity.setStatus(BrokerStatus.ACTIVE);
        brokerEntity.setCommissionPercentage(new BigDecimal("1.5000"));
        brokerEntity.setCreatedAt(Instant.parse("2026-02-01T10:00:00Z"));
        brokerEntity.setUpdatedAt(Instant.parse("2026-02-01T10:05:00Z"));

        responseDto = new BrokerResponseDTO(
                10L,
                "BR-001",
                "Broker One",
                "broker@ex.com",
                "0712345678",
                BrokerStatus.ACTIVE,
                new BigDecimal("1.5000"),
                brokerEntity.getCreatedAt(),
                brokerEntity.getUpdatedAt()
        );

        if (testInfo.getTags().contains("create") && testInfo.getTags().contains("happy-path")) {
            mockCreateHappyPath();
        }
        if (testInfo.getTags().contains("update") && testInfo.getTags().contains("happy-path")) {
            mockUpdateHappyPath();
        }
    }

    private void mockCreateHappyPath() {
        when(brokerRepository.existsByBrokerCodeIgnoreCase("BR-001")).thenReturn(false);
        when(brokerRepository.existsByEmailIgnoreCase("broker@ex.com")).thenReturn(false);
        when(brokerRepository.existsByPhone("0712345678")).thenReturn(false);
    }

    private void mockUpdateHappyPath() {
        when(brokerRepository.findById(10L)).thenReturn(Optional.of(brokerEntity));
        when(brokerRepository.existsByBrokerCodeIgnoreCaseAndIdNot("BR-001", 10L)).thenReturn(false);
        when(brokerRepository.existsByEmailIgnoreCaseAndIdNot("broker@ex.com", 10L)).thenReturn(false);
        when(brokerRepository.existsByPhoneAndIdNot("0712345678", 10L)).thenReturn(false);
    }

    // ================= CREATE =================

    @Tag("create")
    @Tag("happy-path")
    @Test
    void createBroker_shouldCreateAndReturnResponse() {
        // arrange
        when(brokerMapper.toEntity(requestNormalized)).thenReturn(brokerEntity);
        when(brokerRepository.save(brokerEntity)).thenReturn(brokerEntity);
        when(brokerMapper.toDto(brokerEntity)).thenReturn(responseDto);

        // act
        BrokerResponseDTO result = brokerService.createBroker(requestRaw);

        // assert
        assertNotNull(result);
        assertEquals(10L, result.id());
        assertEquals("BR-001", result.brokerCode());
        assertEquals("Broker One", result.name());
        assertEquals("broker@ex.com", result.email());
        assertEquals("0712345678", result.phone());
        assertEquals(BrokerStatus.ACTIVE, result.status());
        assertEquals(new BigDecimal("1.5000"), result.commissionPercentage());
        assertNotNull(result.createdAt());
        assertNotNull(result.updatedAt());

        verify(brokerRepository).existsByBrokerCodeIgnoreCase("BR-001");
        verify(brokerRepository).existsByEmailIgnoreCase("broker@ex.com");
        verify(brokerRepository).existsByPhone("0712345678");

        verify(brokerMapper).toEntity(requestNormalized);
        verify(brokerRepository).save(brokerEntity);
        verify(brokerMapper).toDto(brokerEntity);
        verifyNoMoreInteractions(brokerRepository, brokerMapper);
    }

    @Tag("create")
    @Tag("validation")
    @ParameterizedTest(name = "{0}")
    @MethodSource("createBroker_duplicateCases")
    void createBroker_shouldThrow_whenDuplicate(String caseName,
                                                boolean brokerCodeExists,
                                                boolean emailExists,
                                                boolean phoneExists) {
        // arrange
        when(brokerRepository.existsByBrokerCodeIgnoreCase("BR-001")).thenReturn(brokerCodeExists);
        when(brokerRepository.existsByEmailIgnoreCase("broker@ex.com")).thenReturn(emailExists);
        when(brokerRepository.existsByPhone("0712345678")).thenReturn(phoneExists);

        // act + assert
        assertThrows(BusinessException.class, () -> brokerService.createBroker(requestRaw));

        // verify
        verify(brokerRepository).existsByBrokerCodeIgnoreCase("BR-001");
        verify(brokerRepository).existsByEmailIgnoreCase("broker@ex.com");
        verify(brokerRepository).existsByPhone("0712345678");
        verifyNoInteractions(brokerMapper);
        verifyNoMoreInteractions(brokerRepository);
    }

    private static Stream<Arguments> createBroker_duplicateCases() {
        return Stream.of(
                Arguments.of("brokerCode already exists", true, false, false),
                Arguments.of("email already exists", false, true, false),
                Arguments.of("phone already exists", false, false, true)
        );
    }

    // ================= UPDATE =================

    @Tag("update")
    @Tag("happy-path")
    @Test
    void updateBroker_shouldUpdateAndReturnResponse() {
        // arrange
        when(brokerRepository.save(brokerEntity)).thenReturn(brokerEntity);
        when(brokerMapper.toDto(brokerEntity)).thenReturn(responseDto);

        // act
        BrokerResponseDTO result = brokerService.updateBroker(10L, requestRaw);

        // assert
        assertNotNull(result);
        assertEquals(10L, result.id());

        // verify validations called with normalized values
        verify(brokerRepository).findById(10L);
        verify(brokerRepository).existsByBrokerCodeIgnoreCaseAndIdNot("BR-001", 10L);
        verify(brokerRepository).existsByEmailIgnoreCaseAndIdNot("broker@ex.com", 10L);
        verify(brokerRepository).existsByPhoneAndIdNot("0712345678", 10L);

        verify(brokerRepository).save(brokerEntity);
        verify(brokerMapper).toDto(brokerEntity);
        verifyNoMoreInteractions(brokerRepository, brokerMapper);

        // also check entity got updated with normalized values
        assertEquals("BR-001", brokerEntity.getBrokerCode());
        assertEquals("Broker One", brokerEntity.getName());
        assertEquals("broker@ex.com", brokerEntity.getEmail());
        assertEquals("0712345678", brokerEntity.getPhone());
    }

    @Tag("update")
    @Tag("validation")
    @Test
    void updateBroker_shouldThrow_whenNotFound() {
        when(brokerRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(BusinessException.class, () -> brokerService.updateBroker(999L, requestRaw));

        verify(brokerRepository).findById(999L);
        verifyNoInteractions(brokerMapper);
        verifyNoMoreInteractions(brokerRepository);
    }

    @Tag("update")
    @Tag("validation")
    @ParameterizedTest(name = "{0}")
    @MethodSource("updateBroker_duplicateCases")
    void updateBroker_shouldThrow_whenDuplicateOnUpdate(String caseName,
                                                        boolean codeExists,
                                                        boolean emailExists,
                                                        boolean phoneExists) {

        when(brokerRepository.findById(10L)).thenReturn(Optional.of(brokerEntity));
        when(brokerRepository.existsByBrokerCodeIgnoreCaseAndIdNot("BR-001", 10L)).thenReturn(codeExists);
        when(brokerRepository.existsByEmailIgnoreCaseAndIdNot("broker@ex.com", 10L)).thenReturn(emailExists);
        when(brokerRepository.existsByPhoneAndIdNot("0712345678", 10L)).thenReturn(phoneExists);

        assertThrows(BusinessException.class, () -> brokerService.updateBroker(10L, requestRaw));

        verify(brokerRepository).findById(10L);
        verify(brokerRepository).existsByBrokerCodeIgnoreCaseAndIdNot("BR-001", 10L);
        verify(brokerRepository).existsByEmailIgnoreCaseAndIdNot("broker@ex.com", 10L);
        verify(brokerRepository).existsByPhoneAndIdNot("0712345678", 10L);

        verifyNoInteractions(brokerMapper);
        verifyNoMoreInteractions(brokerRepository);
    }

    @Tag("update")
    @Test
    void updateBroker_shouldHandleNullFields_inNormalize() {
        BrokerRequestDTO nullRequest = new BrokerRequestDTO(
                null, null, null, null,
                BrokerStatus.ACTIVE,
                new BigDecimal("1.5000")
        );

        when(brokerRepository.findById(10L)).thenReturn(Optional.of(brokerEntity));
        when(brokerRepository.existsByBrokerCodeIgnoreCaseAndIdNot(isNull(), eq(10L))).thenReturn(false);
        when(brokerRepository.existsByEmailIgnoreCaseAndIdNot(isNull(), eq(10L))).thenReturn(false);
        when(brokerRepository.existsByPhoneAndIdNot(isNull(), eq(10L))).thenReturn(false);

        when(brokerRepository.save(any(Broker.class))).thenAnswer(inv -> inv.getArgument(0));
        when(brokerMapper.toDto(any(Broker.class))).thenReturn(responseDto);

        brokerService.updateBroker(10L, nullRequest);

        assertNull(brokerEntity.getBrokerCode());
        assertNull(brokerEntity.getName());
        assertNull(brokerEntity.getEmail());
        assertNull(brokerEntity.getPhone());

        verify(brokerRepository).findById(10L);
        verify(brokerRepository).existsByBrokerCodeIgnoreCaseAndIdNot(isNull(), eq(10L));
        verify(brokerRepository).existsByEmailIgnoreCaseAndIdNot(isNull(), eq(10L));
        verify(brokerRepository).existsByPhoneAndIdNot(isNull(), eq(10L));
        verify(brokerRepository).save(brokerEntity);
        verify(brokerMapper).toDto(brokerEntity);
    }


    private static Stream<Arguments> updateBroker_duplicateCases() {
        return Stream.of(
                Arguments.of("brokerCode already exists", true, false, false),
                Arguments.of("email already exists", false, true, false),
                Arguments.of("phone already exists", false, false, true),
                Arguments.of("all duplicates", true, true, true)
        );
    }

    // ================= GET =================

    @Tag("get")
    @Test
    void getBroker_shouldReturnResponse() {
        when(brokerRepository.findById(10L)).thenReturn(Optional.of(brokerEntity));
        when(brokerMapper.toDto(brokerEntity)).thenReturn(responseDto);

        BrokerResponseDTO result = brokerService.getBroker(10L);

        assertNotNull(result);
        assertEquals(10L, result.id());

        verify(brokerRepository).findById(10L);
        verify(brokerMapper).toDto(brokerEntity);
        verifyNoMoreInteractions(brokerRepository, brokerMapper);
    }

    @Tag("get")
    @Test
    void getBroker_shouldThrow_whenNotFound() {
        when(brokerRepository.findById(10L)).thenReturn(Optional.empty());

        assertThrows(BusinessException.class, () -> brokerService.getBroker(10L));

        verify(brokerRepository).findById(10L);
        verifyNoInteractions(brokerMapper);
        verifyNoMoreInteractions(brokerRepository);
    }

    // ================= LIST =================

    @Tag("list")
    @Test
    void listBrokers_shouldReturnPage() {
        PageImpl<Broker> page = new PageImpl<>(List.of(brokerEntity), PageRequest.of(0, 20), 1);
        when(brokerRepository.findAll(any(PageRequest.class))).thenReturn(page);
        when(brokerMapper.toDto(brokerEntity)).thenReturn(responseDto);

        Page<BrokerResponseDTO> result = brokerService.listBrokers(PageRequest.of(0, 20));

        assertEquals(1, result.getTotalElements());

        verify(brokerRepository).findAll(any(PageRequest.class));
        verify(brokerMapper).toDto(brokerEntity);
        verifyNoMoreInteractions(brokerRepository, brokerMapper);
    }

    // ================= ACTIVATE / DEACTIVATE =================

    @Tag("status")
    @Test
    void activateBroker_shouldActivate_whenInactive() {
        brokerEntity.setStatus(BrokerStatus.INACTIVE);

        when(brokerRepository.findById(10L)).thenReturn(Optional.of(brokerEntity));
        when(brokerRepository.save(brokerEntity)).thenReturn(brokerEntity);
        when(brokerMapper.toDto(brokerEntity)).thenReturn(responseDto);

        BrokerResponseDTO result = brokerService.activateBroker(10L);

        assertNotNull(result);
        assertEquals(BrokerStatus.ACTIVE, brokerEntity.getStatus());

        verify(brokerRepository).findById(10L);
        verify(brokerRepository).save(brokerEntity);
        verify(brokerMapper).toDto(brokerEntity);
        verifyNoMoreInteractions(brokerRepository, brokerMapper);
    }

    @Tag("status")
    @Test
    void activateBroker_shouldThrow_whenAlreadyActive() {
        brokerEntity.setStatus(BrokerStatus.ACTIVE);

        when(brokerRepository.findById(10L)).thenReturn(Optional.of(brokerEntity));

        assertThrows(BusinessException.class, () -> brokerService.activateBroker(10L));

        verify(brokerRepository).findById(10L);
        verifyNoInteractions(brokerMapper);
        verifyNoMoreInteractions(brokerRepository);
    }

    @Tag("status")
    @Test
    void deactivateBroker_shouldDeactivate_whenActive() {
        brokerEntity.setStatus(BrokerStatus.ACTIVE);

        when(brokerRepository.findById(10L)).thenReturn(Optional.of(brokerEntity));
        when(brokerRepository.save(brokerEntity)).thenReturn(brokerEntity);
        when(brokerMapper.toDto(brokerEntity)).thenReturn(responseDto);

        BrokerResponseDTO result = brokerService.deactivateBroker(10L);

        assertNotNull(result);
        assertEquals(BrokerStatus.INACTIVE, brokerEntity.getStatus());

        verify(brokerRepository).findById(10L);
        verify(brokerRepository).save(brokerEntity);
        verify(brokerMapper).toDto(brokerEntity);
        verifyNoMoreInteractions(brokerRepository, brokerMapper);
    }

    @Tag("status")
    @Test
    void deactivateBroker_shouldThrow_whenAlreadyInactive() {
        brokerEntity.setStatus(BrokerStatus.INACTIVE);

        when(brokerRepository.findById(10L)).thenReturn(Optional.of(brokerEntity));

        assertThrows(BusinessException.class, () -> brokerService.deactivateBroker(10L));

        verify(brokerRepository).findById(10L);
        verifyNoInteractions(brokerMapper);
        verifyNoMoreInteractions(brokerRepository);
    }
}
