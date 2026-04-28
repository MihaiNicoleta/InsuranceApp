package org.example.insuranceapp.service;

import org.example.insuranceapp.domain.client.Client;
import org.example.insuranceapp.domain.client.ClientChangeHistory;
import org.example.insuranceapp.domain.enums.ClientType;
import org.example.insuranceapp.error.BusinessException;
import org.example.insuranceapp.mapper.ClientMapper;
import org.example.insuranceapp.repository.client.ClientChangeHistoryRepository;
import org.example.insuranceapp.repository.client.ClientRepository;
import org.example.insuranceapp.service.impl.ClientService;
import org.example.insuranceapp.web.dto.client.ClientIdentityPatchRequestDTO;
import org.example.insuranceapp.web.dto.client.ClientRequestDTO;
import org.example.insuranceapp.web.dto.client.ClientResponseDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.util.List;
import java.util.Optional;

import static org.example.insuranceapp.util.ClientTestDataFactory.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ClientServiceTest {

    @Mock
    private ClientRepository clientRepository;

    @Mock
    private ClientMapper clientMapper;

    @Mock
    private ClientChangeHistoryRepository clientChangeHistoryRepository;

    @InjectMocks
    private ClientService clientService;

    private ClientRequestDTO request;
    private ClientResponseDTO responseDto;
    private Client entity;

    @BeforeEach
    void setUp() {
        request = aValidClientRequest();
        responseDto = aClientResponse(1L);
        entity = aClientEntity(1L);
    }

    // ~~~~~~~~~~~~~~~~ CREATE ~~~~~~~~~~~~~~~~

    @Tag("create")
    @Tag("happy-path")
    @Test
    void createClient_shouldCreateAndReturnResponse() {
        when(clientMapper.toEntity(request)).thenReturn(entity);
        when(clientRepository.existsByIdentifier("1234567890123")).thenReturn(false);
        when(clientRepository.existsByEmailIgnoreCase("ion@example.com")).thenReturn(false);
        when(clientRepository.existsByPhone("0722123456")).thenReturn(false);
        when(clientRepository.save(entity)).thenReturn(entity);
        when(clientMapper.toDto(entity)).thenReturn(responseDto);

        ClientResponseDTO result = clientService.createClient(request);

        assertNotNull(result);
        assertEquals(1L, result.id());
        verify(clientRepository).existsByIdentifier("1234567890123");
        verify(clientRepository).save(entity);
        verify(clientMapper).toDto(entity);
    }

    @Tag("create")
    @Tag("validation")
    @Test
    void createClient_shouldThrow_whenIdentifierExists() {
        when(clientRepository.existsByIdentifier("1234567890123")).thenReturn(true);

        assertThrows(BusinessException.class, () -> clientService.createClient(request));

        verify(clientRepository).existsByIdentifier("1234567890123");
        verifyNoInteractions(clientMapper);
    }

    @Tag("create")
    @Tag("validation")
    @Test
    void createClient_shouldThrow_whenEmailAlreadyExists() {
        when(clientRepository.existsByIdentifier("1234567890123")).thenReturn(false);
        when(clientRepository.existsByEmailIgnoreCase("ion@example.com")).thenReturn(true);
        when(clientRepository.existsByPhone("0722123456")).thenReturn(false);

        assertThrows(BusinessException.class, () -> clientService.createClient(request));

        verify(clientRepository).existsByIdentifier("1234567890123");
        verify(clientRepository).existsByEmailIgnoreCase("ion@example.com");
        verify(clientRepository).existsByPhone("0722123456");
        verify(clientRepository, never()).save(any());
        verifyNoInteractions(clientMapper);
    }

    @Tag("create")
    @Tag("validation")
    @Test
    void createClient_shouldThrow_whenPhoneAlreadyExists() {
        when(clientRepository.existsByIdentifier("1234567890123")).thenReturn(false);
        when(clientRepository.existsByEmailIgnoreCase("ion@example.com")).thenReturn(false);
        when(clientRepository.existsByPhone("0722123456")).thenReturn(true);

        assertThrows(BusinessException.class, () -> clientService.createClient(request));

        verify(clientRepository).existsByIdentifier("1234567890123");
        verify(clientRepository).existsByEmailIgnoreCase("ion@example.com");
        verify(clientRepository).existsByPhone("0722123456");
        verify(clientRepository, never()).save(any());
        verifyNoInteractions(clientMapper);
    }

    @Tag("create")
    @Tag("validation")
    @Test
    void createClient_shouldThrow_whenIndividualIdentifierNotNumeric() {
        ClientRequestDTO bad = new ClientRequestDTO(ClientType.INDIVIDUAL, request.name(), "RO123", request.email(), request.phone(), request.addressLine());

        assertThrows(BusinessException.class, () -> clientService.createClient(bad));

        verifyNoInteractions(clientMapper);
        verify(clientRepository, never()).save(any());
    }

    @Tag("create")
    @Tag("validation")
    @Test
    void createClient_shouldThrow_whenIndividualCnpLengthInvalid() {
        ClientRequestDTO bad = new ClientRequestDTO(ClientType.INDIVIDUAL, request.name(), "123", request.email(), request.phone(), request.addressLine());

        assertThrows(BusinessException.class, () -> clientService.createClient(bad));

        verifyNoInteractions(clientMapper);
        verify(clientRepository, never()).save(any());
    }

    @Tag("create")
    @Tag("validation")
    @Test
    void createClient_shouldThrow_whenIdentifierIsNull() {
        ClientRequestDTO bad = new ClientRequestDTO(
                request.clientType(),
                request.name(),
                null,
                request.email(),
                request.phone(),
                request.addressLine()
        );

        assertThrows(BusinessException.class, () -> clientService.createClient(bad));

        verifyNoInteractions(clientMapper);
        verify(clientRepository, never()).save(any());
    }


    @Tag("create")
    @Tag("happy-path")
    @Test
    void createClient_shouldNormalizeIdentifier_trimAndUppercase() {
        ClientRequestDTO reqWithSpaces = new ClientRequestDTO(ClientType.COMPANY, "Firma SRL", " ro987654321 ", // should become RO987654321
                "firma@example.com",
                "0711111111",
                "Adresa"
        );

        Client entityToSave = aClientEntity(1L);
        entityToSave.setClientType(ClientType.COMPANY);
        entityToSave.setIdentifier("RO987654321");
        entityToSave.setEmail("firma@example.com");
        entityToSave.setPhone("0711111111");
        entityToSave.setName("Firma SRL");
        entityToSave.setAddressLine("Adresa");

        ClientResponseDTO response = new ClientResponseDTO(1L, ClientType.COMPANY, "Firma SRL", "RO987654321", "firma@example.com", "0711111111", "Adresa");

        when(clientRepository.existsByIdentifier("RO987654321")).thenReturn(false);
        when(clientRepository.existsByEmailIgnoreCase("firma@example.com")).thenReturn(false);
        when(clientRepository.existsByPhone("0711111111")).thenReturn(false);

        when(clientMapper.toEntity(reqWithSpaces)).thenReturn(entityToSave);
        when(clientRepository.save(any(Client.class))).thenReturn(entityToSave);
        when(clientMapper.toDto(entityToSave)).thenReturn(response);

        ClientResponseDTO result = clientService.createClient(reqWithSpaces);

        assertNotNull(result);
        assertEquals("RO987654321", result.identifier());

        verify(clientRepository).existsByIdentifier("RO987654321");
        verify(clientRepository).save(argThat(c -> "RO987654321".equals(c.getIdentifier())));
    }

    @Tag("create")
    @Test
    void createClient_shouldCreateCompany_whenIdentifierIsShortButNumeric() {
        ClientRequestDTO req = new ClientRequestDTO(
                ClientType.COMPANY,
                "Firma",
                "1",
                "firma@example.com",
                "0711111111",
                "Adr"
        );

        when(clientRepository.existsByIdentifier("1")).thenReturn(false);
        when(clientRepository.existsByEmailIgnoreCase("firma@example.com")).thenReturn(false);
        when(clientRepository.existsByPhone("0711111111")).thenReturn(false);

        when(clientMapper.toEntity(req)).thenReturn(entity);
        when(clientRepository.save(any(Client.class))).thenReturn(entity);
        when(clientMapper.toDto(entity)).thenReturn(responseDto);

        ClientResponseDTO result = clientService.createClient(req);

        assertNotNull(result);

        verify(clientRepository).existsByIdentifier("1");
        verify(clientRepository).existsByEmailIgnoreCase("firma@example.com");
        verify(clientRepository).existsByPhone("0711111111");
        verify(clientRepository).save(any(Client.class));
        verify(clientMapper).toDto(entity);
    }


    // ~~~~~~~~~~~~~~~~ UPDATE ~~~~~~~~~~~~~~~~

    @Tag("update")
    @Test
    void updateClient_shouldUpdateAndReturnResponse() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(clientRepository.existsByEmailIgnoreCaseAndIdNot("ion@example.com", 1L)).thenReturn(false);
        when(clientRepository.existsByPhoneAndIdNot("0722123456", 1L)).thenReturn(false);
        when(clientRepository.save(entity)).thenReturn(entity);
        when(clientMapper.toDto(entity)).thenReturn(responseDto);

        ClientResponseDTO result = clientService.updateClient(1L, request);

        assertNotNull(result);
        assertEquals(1L, result.id());
        verify(clientRepository).findById(1L);
        verify(clientRepository).save(entity);
        verify(clientMapper).toDto(entity);
    }

    @Tag("update")
    @Test
    void updateClient_shouldThrow_whenIdentifierChanged() {
        ClientRequestDTO changed = new ClientRequestDTO(
                request.clientType(),
                request.name(),
                "DIFFERENT_ID",
                request.email(),
                request.phone(),
                request.addressLine()
        );

        when(clientRepository.findById(1L)).thenReturn(Optional.of(entity));

        assertThrows(BusinessException.class, () -> clientService.updateClient(1L, changed));

        verify(clientRepository).findById(1L);
        verifyNoMoreInteractions(clientRepository);
    }

    @Tag("update")
    @Tag("validation")
    @Test
    void updateClient_shouldThrow_whenClientNotFound() {
        when(clientRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(BusinessException.class, () -> clientService.updateClient(999L, request));

        verify(clientRepository).findById(999L);
        verify(clientRepository, never()).save(any());
        verifyNoInteractions(clientMapper);
    }


    @Tag("update")
    @Tag("validation")
    @Test
    void updateClient_shouldThrow_whenEmailAlreadyExistsForAnotherClient() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(clientRepository.existsByEmailIgnoreCaseAndIdNot("ion@example.com", 1L)).thenReturn(true);
        when(clientRepository.existsByPhoneAndIdNot("0722123456", 1L)).thenReturn(false);

        assertThrows(BusinessException.class, () -> clientService.updateClient(1L, request));

        verify(clientRepository).findById(1L);
        verify(clientRepository).existsByEmailIgnoreCaseAndIdNot("ion@example.com", 1L);
        verify(clientRepository, never()).save(any());
        verifyNoInteractions(clientMapper);
    }

    @Tag("update")
    @Tag("validation")
    @Test
    void updateClient_shouldThrow_whenPhoneAlreadyExistsForAnotherClient() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(clientRepository.existsByEmailIgnoreCaseAndIdNot("ion@example.com", 1L)).thenReturn(false);
        when(clientRepository.existsByPhoneAndIdNot("0722123456", 1L)).thenReturn(true);

        assertThrows(BusinessException.class, () -> clientService.updateClient(1L, request));

        verify(clientRepository).findById(1L);
        verify(clientRepository).existsByPhoneAndIdNot("0722123456", 1L);
        verify(clientRepository, never()).save(any());
        verifyNoInteractions(clientMapper);
    }

    @Tag("update")
    @Test
    void updateClient_shouldNotThrow_whenIdentifierProvidedButSameAsExisting() {
        ClientRequestDTO sameIdentifier = new ClientRequestDTO(
                request.clientType(),
                request.name(),
                entity.getIdentifier(), // SAME as existing
                request.email(),
                request.phone(),
                request.addressLine()
        );

        when(clientRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(clientRepository.existsByEmailIgnoreCaseAndIdNot("ion@example.com", 1L)).thenReturn(false);
        when(clientRepository.existsByPhoneAndIdNot("0722123456", 1L)).thenReturn(false);
        when(clientRepository.save(entity)).thenReturn(entity);
        when(clientMapper.toDto(entity)).thenReturn(responseDto);

        ClientResponseDTO result = clientService.updateClient(1L, sameIdentifier);

        assertNotNull(result);
        verify(clientRepository).save(entity);
        verify(clientMapper).toDto(entity);
    }

    @Tag("update")
    @Test
    void updateClient_shouldTrimEmailAndPhone_beforeValidation() {
        ClientRequestDTO reqWithSpaces = new ClientRequestDTO(
                request.clientType(),
                request.name(),
                request.identifier(),
                "  ion@example.com  ",
                " 0722123456 ",
                request.addressLine()
        );

        when(clientRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(clientRepository.existsByEmailIgnoreCaseAndIdNot("ion@example.com", 1L)).thenReturn(false);
        when(clientRepository.existsByPhoneAndIdNot("0722123456", 1L)).thenReturn(false);
        when(clientRepository.save(entity)).thenReturn(entity);
        when(clientMapper.toDto(entity)).thenReturn(responseDto);

        clientService.updateClient(1L, reqWithSpaces);

        verify(clientRepository).existsByEmailIgnoreCaseAndIdNot("ion@example.com", 1L);
        verify(clientRepository).existsByPhoneAndIdNot("0722123456", 1L);
    }

    @Test
    void updateClient_shouldSkipUniquenessChecks_whenEmailAndPhoneNull() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(entity));

        ClientRequestDTO req = new ClientRequestDTO(
                request.clientType(),
                request.name(),
                entity.getIdentifier(),
                null,
                null,
                request.addressLine()
        );

        when(clientRepository.save(entity)).thenReturn(entity);
        when(clientMapper.toDto(entity)).thenReturn(responseDto);

        clientService.updateClient(1L, req);

        verify(clientRepository, never()).existsByEmailIgnoreCaseAndIdNot(anyString(), anyLong());
        verify(clientRepository, never()).existsByPhoneAndIdNot(anyString(), anyLong());
        verify(clientRepository).save(entity);
    }

    @Test
    void updateClient_shouldThrow_whenEmailAndPhoneAlreadyExistForOthers() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(clientRepository.existsByEmailIgnoreCaseAndIdNot("ion@example.com", 1L)).thenReturn(true);
        when(clientRepository.existsByPhoneAndIdNot("0722123456", 1L)).thenReturn(true);

        assertThrows(BusinessException.class, () -> clientService.updateClient(1L, request));

        verify(clientRepository, never()).save(any());
        verifyNoInteractions(clientMapper);
    }

    // ~~~~~~~~~~~~~~~~ GET ~~~~~~~~~~~~~~~~

    @Tag("get")
    @Test
    void getClient_shouldReturnResponse() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(clientMapper.toDto(entity)).thenReturn(responseDto);

        ClientResponseDTO result = clientService.getClient(1L);

        assertNotNull(result);
        assertEquals(1L, result.id());
        verify(clientRepository).findById(1L);
        verify(clientMapper).toDto(entity);
    }

    @Tag("get")
    @Test
    void getClient_shouldThrow_whenNotFound() {
        when(clientRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(BusinessException.class, () -> clientService.getClient(999L));
        verify(clientRepository).findById(999L);
    }

    // ~~~~~~~~~~~~~~~~ SEARCH ~~~~~~~~~~~~~~~~

    @Tag("search")
    @Test
    void searchClients_shouldReturnPage_whenNameSearch() {
        Page<Client> page = new PageImpl<>(List.of(entity), PageRequest.of(0, 20), 1);
        when(clientRepository.findByNameContainingIgnoreCase(eq("Ion"), any(Pageable.class))).thenReturn(page);
        when(clientMapper.toDto(entity)).thenReturn(responseDto);

        Page<ClientResponseDTO> result = clientService.searchClients("Ion", null, PageRequest.of(0, 20));

        assertEquals(1, result.getTotalElements());
        verify(clientRepository).findByNameContainingIgnoreCase(eq("Ion"), any(Pageable.class));
        verify(clientMapper).toDto(entity);
    }

    @Tag("search")
    @Test
    void searchClients_shouldReturnSingleResult_whenIdentifierProvided() {
        when(clientRepository.findByIdentifier("1234567890123")).thenReturn(Optional.of(entity));
        when(clientMapper.toDto(entity)).thenReturn(responseDto);

        Page<ClientResponseDTO> result = clientService.searchClients(null, "1234567890123", PageRequest.of(0, 20));
        assertEquals(1, result.getTotalElements());
        verify(clientRepository).findByIdentifier("1234567890123");
        verify(clientMapper).toDto(entity);
    }

    @Tag("search")
    @Test
    void searchClients_shouldReturnSingleResult_whenIdentifierAndNameProvided() {
        when(clientRepository.findByIdentifierAndNameContainingIgnoreCase("1234567890123", "Ion"))
                .thenReturn(Optional.of(entity));
        when(clientMapper.toDto(entity)).thenReturn(responseDto);

        Page<ClientResponseDTO> result = clientService.searchClients("Ion", "1234567890123", PageRequest.of(0, 20));

        assertEquals(1, result.getTotalElements());
        verify(clientRepository).findByIdentifierAndNameContainingIgnoreCase("1234567890123", "Ion");
        verify(clientMapper).toDto(entity);
    }

    @Tag("search")
    @Test
    void searchClients_shouldThrow_whenIdentifierProvidedButNotFound() {
        when(clientRepository.findByIdentifier("1234567890123")).thenReturn(Optional.empty());

        Pageable pageable = PageRequest.of(0, 20);

        assertThrows(BusinessException.class,
                () -> clientService.searchClients(null, "1234567890123", pageable));

        verify(clientRepository).findByIdentifier("1234567890123");
        verifyNoInteractions(clientMapper);
    }

    @Tag("search")
    @Test
    void searchClients_shouldUseFindByIdentifier_whenNameIsOnlySpaces() {
        when(clientRepository.findByIdentifier("1234567890123")).thenReturn(Optional.of(entity));
        when(clientMapper.toDto(entity)).thenReturn(responseDto);

        Page<ClientResponseDTO> result =
                clientService.searchClients("   ", "1234567890123", PageRequest.of(0, 20));

        assertEquals(1, result.getTotalElements());
        verify(clientRepository).findByIdentifier("1234567890123");
        verify(clientRepository, never())
                .findByIdentifierAndNameContainingIgnoreCase(anyString(), anyString());
    }


    @Tag("search")
    @Test
    void searchClients_shouldThrow_whenIdentifierAndNameProvidedButNotFound() {
        when(clientRepository.findByIdentifierAndNameContainingIgnoreCase("1234567890123", "Ion"))
                .thenReturn(Optional.empty());

        Pageable pageable = PageRequest.of(0, 20);

        assertThrows(BusinessException.class,
                () -> clientService.searchClients("Ion", "1234567890123", pageable));

        verify(clientRepository).findByIdentifierAndNameContainingIgnoreCase("1234567890123", "Ion");
        verifyNoInteractions(clientMapper);
    }

    @Test
    void searchClients_shouldDoNameSearch_whenIdentifierBlank() {
        Page<Client> page = new PageImpl<>(List.of(entity), PageRequest.of(0, 20), 1);
        when(clientRepository.findByNameContainingIgnoreCase(eq("Ion"), any(Pageable.class))).thenReturn(page);
        when(clientMapper.toDto(entity)).thenReturn(responseDto);

        Page<ClientResponseDTO> result = clientService.searchClients("Ion", "   ", PageRequest.of(0, 20));

        assertEquals(1, result.getTotalElements());
        verify(clientRepository).findByNameContainingIgnoreCase(eq("Ion"), any(Pageable.class));
        verify(clientRepository, never()).findByIdentifier(anyString());
        verify(clientRepository, never()).findByIdentifierAndNameContainingIgnoreCase(anyString(), anyString());
    }


    // ~~~~~~~~~~~~~~~~ PATCH IDENTITY ~~~~~~~~~~~~~~~~

    @Tag("patch")
    @Test
    void patchIdentity_shouldPatchAndSaveHistory() {
        ClientIdentityPatchRequestDTO patchReq = aValidIdentityPatchRequest();
        // existing entity is INDIVIDUAL with identifier "1234567890123"
        when(clientRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(clientRepository.existsByIdentifier("RO987654321")).thenReturn(false);
        when(clientRepository.save(any(Client.class))).thenReturn(entity);
        when(clientMapper.toDto(any(Client.class))).thenReturn(responseDto);

        ClientResponseDTO result = clientService.patchIdentity(1L, patchReq, "tester");

        assertNotNull(result);

        verify(clientChangeHistoryRepository, atLeastOnce()).save(any(ClientChangeHistory.class));
        verify(clientRepository).save(any(Client.class));
        verify(clientMapper).toDto(any(Client.class));
    }

    @Tag("patch")
    @Test
    void patchIdentity_shouldThrow_whenIdentifierAlreadyExists() {
        ClientIdentityPatchRequestDTO patchReq = aValidIdentityPatchRequest();

        when(clientRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(clientRepository.existsByIdentifier("RO987654321")).thenReturn(true);

        assertThrows(BusinessException.class, () -> clientService.patchIdentity(1L, patchReq, "tester"));

        verify(clientRepository).findById(1L);
    }

    @Tag("patch")
    @Tag("validation")
    @Test
    void patchIdentity_shouldThrow_whenTypeChangesButIdentifierDoesNotChange() {
        // entity currently INDIVIDUAL with identifier 1234567890123
        when(clientRepository.findById(1L)).thenReturn(Optional.of(entity));

        // request changes type but keeps same identifier -> must throw
        ClientIdentityPatchRequestDTO patchReq = aIdentityPatchRequest(ClientType.COMPANY, "1234567890123", "reason");

        assertThrows(BusinessException.class, () -> clientService.patchIdentity(1L, patchReq, "tester"));

        verify(clientRepository).findById(1L);
        verify(clientRepository, never()).save(any());
        verifyNoInteractions(clientMapper);
    }

    @Tag("patch")
    @Test
    void patchIdentity_shouldReturnSameClient_whenNoChangesDetected() {
        // make entity match request exactly
        entity.setClientType(ClientType.INDIVIDUAL);
        entity.setIdentifier("1234567890123");

        when(clientRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(clientMapper.toDto(entity)).thenReturn(responseDto);

        ClientIdentityPatchRequestDTO same = aIdentityPatchRequest(ClientType.INDIVIDUAL, "1234567890123", "reason");

        ClientResponseDTO result = clientService.patchIdentity(1L, same, "tester");

        assertNotNull(result);
        verify(clientRepository).findById(1L);
        verify(clientRepository, never()).save(any());
        verify(clientChangeHistoryRepository, never()).save(any());
        verify(clientMapper).toDto(entity);
    }

    @Tag("patch")
    @Tag("validation")
    @Test
    void patchIdentity_shouldThrow_whenCompanyIdentifierInvalidFormat() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(entity));

        ClientIdentityPatchRequestDTO bad = aIdentityPatchRequest(ClientType.COMPANY, "ABC", "reason");

        assertThrows(BusinessException.class, () -> clientService.patchIdentity(1L, bad, "tester"));

        verify(clientRepository).findById(1L);
        verify(clientRepository, never()).save(any());
        verify(clientChangeHistoryRepository, never()).save(any());
    }

    @Tag("patch")
    @Test
    void patchIdentity_shouldDefaultChangedByToSystem_whenHeaderMissing() {
        ClientIdentityPatchRequestDTO patchReq = aValidIdentityPatchRequest();

        when(clientRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(clientRepository.existsByIdentifier("RO987654321")).thenReturn(false);
        when(clientRepository.save(any(Client.class))).thenReturn(entity);
        when(clientMapper.toDto(any(Client.class))).thenReturn(responseDto);

        clientService.patchIdentity(1L, patchReq, null);

        ArgumentCaptor<ClientChangeHistory> captor = ArgumentCaptor.forClass(ClientChangeHistory.class);
        verify(clientChangeHistoryRepository, atLeastOnce()).save(captor.capture());

        // at least one history entry should have "system"
        boolean hasSystem = captor.getAllValues().stream().anyMatch(h -> "system".equals(h.getChangedBy()));
        assertTrue(hasSystem);
    }

    @Tag("patch")
    @Test
    void patchIdentity_shouldDefaultChangedByToSystem_whenHeaderBlank() {
        ClientIdentityPatchRequestDTO patchReq = aValidIdentityPatchRequest();

        when(clientRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(clientRepository.existsByIdentifier("RO987654321")).thenReturn(false);
        when(clientRepository.save(any(Client.class))).thenReturn(entity);
        when(clientMapper.toDto(any(Client.class))).thenReturn(responseDto);

        clientService.patchIdentity(1L, patchReq, "   ");

        ArgumentCaptor<ClientChangeHistory> captor = ArgumentCaptor.forClass(ClientChangeHistory.class);
        verify(clientChangeHistoryRepository, atLeastOnce()).save(captor.capture());

        assertTrue(captor.getAllValues().stream().anyMatch(h -> "system".equals(h.getChangedBy())));
    }


    @Tag("patch")
    @Test
    void patchIdentity_shouldSaveClientTypeHistory_whenTypeChanged() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(entity));

        ClientIdentityPatchRequestDTO patchReq = aIdentityPatchRequest(ClientType.COMPANY, "RO987654321", "reason");

        when(clientRepository.existsByIdentifier("RO987654321")).thenReturn(false);
        when(clientRepository.save(any(Client.class))).thenReturn(entity);
        when(clientMapper.toDto(any(Client.class))).thenReturn(responseDto);

        clientService.patchIdentity(1L, patchReq, "tester");

        ArgumentCaptor<ClientChangeHistory> captor = ArgumentCaptor.forClass(ClientChangeHistory.class);
        verify(clientChangeHistoryRepository, atLeastOnce()).save(captor.capture());

        boolean hasTypeHistory = captor.getAllValues().stream()
                .anyMatch(h -> h.getField() == ClientChangeHistory.Field.CLIENT_TYPE);

        assertTrue(hasTypeHistory, "Expected CLIENT_TYPE history entry when type changed");
    }

    @Test
    void patchIdentity_shouldSaveOnlyIdentifierHistory_whenOnlyIdentifierChanges() {
        // entity: INDIVIDUAL, id "1234567890123"
        when(clientRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(clientRepository.existsByIdentifier("9999999999999")).thenReturn(false);
        when(clientRepository.save(any(Client.class))).thenReturn(entity);
        when(clientMapper.toDto(any(Client.class))).thenReturn(responseDto);

        ClientIdentityPatchRequestDTO req =
                aIdentityPatchRequest(ClientType.INDIVIDUAL, "9999999999999", "reason");

        clientService.patchIdentity(1L, req, "tester");

        ArgumentCaptor<ClientChangeHistory> captor = ArgumentCaptor.forClass(ClientChangeHistory.class);
        verify(clientChangeHistoryRepository, atLeastOnce()).save(captor.capture());

        boolean hasIdHistory = captor.getAllValues().stream()
                .anyMatch(h -> h.getField() == ClientChangeHistory.Field.IDENTIFICATION_NUMBER);
        boolean hasTypeHistory = captor.getAllValues().stream()
                .anyMatch(h -> h.getField() == ClientChangeHistory.Field.CLIENT_TYPE);

        assertTrue(hasIdHistory);
        assertFalse(hasTypeHistory);
    }

    @Test
    void patchIdentity_shouldTrimReason_beforeSavingHistory() {
        when(clientRepository.findById(1L)).thenReturn(Optional.of(entity));
        when(clientRepository.existsByIdentifier("RO987654321")).thenReturn(false);
        when(clientRepository.save(any(Client.class))).thenReturn(entity);
        when(clientMapper.toDto(any(Client.class))).thenReturn(responseDto);

        ClientIdentityPatchRequestDTO req =
                aIdentityPatchRequest(ClientType.COMPANY, "RO987654321", "  reason with spaces  ");

        clientService.patchIdentity(1L, req, "tester");

        ArgumentCaptor<ClientChangeHistory> captor = ArgumentCaptor.forClass(ClientChangeHistory.class);
        verify(clientChangeHistoryRepository, atLeastOnce()).save(captor.capture());

        assertTrue(captor.getAllValues().stream().anyMatch(h -> "reason with spaces".equals(h.getReason())));
    }


}
