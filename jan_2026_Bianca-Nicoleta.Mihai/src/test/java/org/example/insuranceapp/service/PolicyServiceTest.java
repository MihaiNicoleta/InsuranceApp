package org.example.insuranceapp.service;

import org.example.insuranceapp.domain.Broker;
import org.example.insuranceapp.domain.building.Building;
import org.example.insuranceapp.domain.client.Client;
import org.example.insuranceapp.domain.currency.Currency;
import org.example.insuranceapp.domain.enums.BrokerStatus;
import org.example.insuranceapp.domain.enums.BuildingType;
import org.example.insuranceapp.domain.enums.PolicyStatus;
import org.example.insuranceapp.domain.policy.Policy;
import org.example.insuranceapp.domain.policy.PolicyAppliedAdjustment;
import org.example.insuranceapp.error.BusinessException;
import org.example.insuranceapp.mapper.PolicyMapper;
import org.example.insuranceapp.repository.broker.BrokerRepository;
import org.example.insuranceapp.repository.building.BuildingRepository;
import org.example.insuranceapp.repository.client.ClientRepository;
import org.example.insuranceapp.repository.currency.CurrencyRepository;
import org.example.insuranceapp.repository.policy.PolicyAppliedAdjustmentRepository;
import org.example.insuranceapp.repository.policy.PolicyRepository;
import org.example.insuranceapp.service.impl.PolicyCalculationResult;
import org.example.insuranceapp.service.impl.PolicyCalculationService;
import org.example.insuranceapp.service.impl.PolicyService;
import org.example.insuranceapp.web.dto.policy.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static org.example.insuranceapp.util.PolicyTestDataFactory.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PolicyServiceTest {

    @Mock
    private PolicyRepository policyRepository;
    @Mock
    private PolicyAppliedAdjustmentRepository appliedAdjustmentRepository;

    @Mock
    private ClientRepository clientRepository;
    @Mock
    private BuildingRepository buildingRepository;
    @Mock
    private BrokerRepository brokerRepository;
    @Mock
    private CurrencyRepository currencyRepository;

    @Mock
    private PolicyCalculationService calculationService;
    @Mock
    private PolicyMapper policyMapper;
    @Mock
    private ObjectMapper objectMapper;

    @InjectMocks
    private PolicyService policyService;

    private Client client;
    private Client otherClient;
    private Building building;
    private Broker broker;
    private Currency currency;

    private PolicyCreateRequestDTO createReq;

    @BeforeEach
    void setUp() {
        client = aClient(1L);
        otherClient = aClient(2L);

        building = aBuildingWithGeography(10L, client, BuildingType.RESIDENTIAL,
                Set.of(org.example.insuranceapp.domain.enums.RiskIndicator.FIRE_RISK));

        broker = aBroker(10L, BrokerStatus.ACTIVE, new BigDecimal("2.0000"));
        currency = aCurrency(100L, "EUR", true);

        createReq = aValidCreateRequest(client.getId(), building.getId(), broker.getId(), currency.getId());
    }

    // ================= CREATE DRAFT =================

    @Tag("create")
    @Tag("happy-path")
    @Test
    void createDraftPolicy_shouldCreatePolicyAndSaveAdjustments() throws Exception {
        when(clientRepository.findById(createReq.clientId())).thenReturn(Optional.of(client));
        when(buildingRepository.findWithGeographyById(createReq.buildingId())).thenReturn(Optional.of(building));
        when(brokerRepository.findById(createReq.brokerId())).thenReturn(Optional.of(broker));
        when(currencyRepository.findById(createReq.currencyId())).thenReturn(Optional.of(currency));

        PolicyCalculationResult calc = new PolicyCalculationResult(
                new BigDecimal("111.00"),
                someAdjustments()
        );
        when(calculationService.calculate(createReq.basePremium(), broker, building, createReq.startDate()))
                .thenReturn(calc);

        when(objectMapper.writeValueAsString(calc.appliedAdjustments()))
                .thenReturn("[{\"source\":\"BROKER_COMMISSION\"}]");

        // policy save (simulate DB id)
        when(policyRepository.save(any(Policy.class))).thenAnswer(inv -> {
            Policy p = inv.getArgument(0);
            p.setId(999L);
            return p;
        });

        when(appliedAdjustmentRepository.save(any(PolicyAppliedAdjustment.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        when(policyMapper.toDto(any(Policy.class))).thenAnswer(inv -> aPolicyResponse(inv.getArgument(0)));

        PolicyResponseDTO res = policyService.createDraftPolicy(createReq);

        assertNotNull(res);
        assertEquals(PolicyStatus.DRAFT, res.status());
        assertEquals(999L, res.id());
        assertEquals(new BigDecimal("100.00"), res.basePremium());
        assertEquals(new BigDecimal("111.00"), res.finalPremium());

        verify(clientRepository).findById(1L);
        verify(buildingRepository).findWithGeographyById(10L);
        verify(brokerRepository).findById(10L);
        verify(currencyRepository).findById(100L);
        verify(calculationService).calculate(createReq.basePremium(), broker, building, createReq.startDate());
        verify(objectMapper).writeValueAsString(calc.appliedAdjustments());
        verify(policyRepository).save(any(Policy.class));
        verify(appliedAdjustmentRepository).save(any(PolicyAppliedAdjustment.class));
        verify(policyMapper).toDto(any(Policy.class));
    }

    @Tag("create")
    @Tag("validation")
    @Test
    void createDraftPolicy_shouldThrow_whenInvalidPeriod() {
        PolicyCreateRequestDTO bad = new PolicyCreateRequestDTO(
                1L, 10L, 10L, 100L,
                new BigDecimal("100.00"),
                LocalDate.of(2026, 3, 10),
                LocalDate.of(2026, 3, 10)
        );

        assertThrows(BusinessException.class, () -> policyService.createDraftPolicy(bad));

        verifyNoInteractions(clientRepository, buildingRepository, brokerRepository, currencyRepository,
                calculationService, policyRepository, appliedAdjustmentRepository, policyMapper, objectMapper);
    }

    @Tag("create")
    @Tag("validation")
    @Test
    void createDraftPolicy_shouldThrow_whenBuildingNotOwnedByClient() {
        Building body = aBuildingWithGeography(10L, otherClient, BuildingType.RESIDENTIAL, Set.of());

        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(buildingRepository.findWithGeographyById(10L)).thenReturn(Optional.of(body));

        assertThrows(BusinessException.class, () -> policyService.createDraftPolicy(createReq));

        verify(clientRepository).findById(1L);
        verify(buildingRepository).findWithGeographyById(10L);
        verifyNoMoreInteractions(clientRepository, buildingRepository);
        verifyNoInteractions(brokerRepository, currencyRepository, calculationService, policyRepository, appliedAdjustmentRepository, policyMapper, objectMapper);
    }

    @Tag("create")
    @Tag("validation")
    @Test
    void createDraftPolicy_shouldThrow_whenBrokerInactive() {
        Broker inactive = aBroker(10L, BrokerStatus.INACTIVE, new BigDecimal("2.0000"));

        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(buildingRepository.findWithGeographyById(10L)).thenReturn(Optional.of(building));
        when(brokerRepository.findById(10L)).thenReturn(Optional.of(inactive));

        assertThrows(BusinessException.class, () -> policyService.createDraftPolicy(createReq));

        verifyNoInteractions(currencyRepository, calculationService, policyRepository, appliedAdjustmentRepository, policyMapper, objectMapper);
    }

    @Tag("create")
    @Tag("validation")
    @Test
    void createDraftPolicy_shouldThrow_whenCurrencyInactive() {
        Currency inactive = aCurrency(100L, "EUR", false);

        when(clientRepository.findById(1L)).thenReturn(Optional.of(client));
        when(buildingRepository.findWithGeographyById(10L)).thenReturn(Optional.of(building));
        when(brokerRepository.findById(10L)).thenReturn(Optional.of(broker));
        when(currencyRepository.findById(100L)).thenReturn(Optional.of(inactive));

        assertThrows(BusinessException.class, () -> policyService.createDraftPolicy(createReq));

        verifyNoInteractions(calculationService, policyRepository, appliedAdjustmentRepository, policyMapper, objectMapper);
    }

    @Tag("list")
    @Test
    void listPolicies_shouldWorkWithNoFilters() {
        Pageable pageable = PageRequest.of(0, 10);

        when(policyRepository.findAllFiltered(
                isNull(), isNull(), isNull(),
                isNull(), isNull(),
                eq(pageable)
        )).thenReturn(Page.empty(pageable));

        Page<PolicyResponseDTO> res = policyService.listPolicies(
                null, null, null, null, null, pageable
        );

        assertNotNull(res);
        assertEquals(0, res.getTotalElements());

        verify(policyRepository).findAllFiltered(
                isNull(), isNull(), isNull(),
                isNull(), isNull(),
                eq(pageable)
        );
        verifyNoInteractions(policyMapper);
    }

    @Tag("list")
    @Test
    void listPolicies_shouldCallRepositoryFilteredQuery() {
        Pageable pageable = PageRequest.of(0, 10);

        LocalDate s = LocalDate.of(2026, 2, 1);
        LocalDate e = LocalDate.of(2026, 4, 1);

        when(policyRepository.findAllFiltered(
                1L, 10L, PolicyStatus.ACTIVE,
                s, e,
                pageable
        )).thenReturn(Page.empty(pageable));

        Page<PolicyResponseDTO> res = policyService.listPolicies(
                1L, 10L, PolicyStatus.ACTIVE, s, e, pageable
        );

        assertNotNull(res);

        verify(policyRepository).findAllFiltered(
                1L, 10L, PolicyStatus.ACTIVE,
                s, e,
                pageable
        );
    }


    // ================= ACTIVATE =================

    @Tag("activate")
    @Tag("happy-path")
    @Test
    void activatePolicy_shouldRecalculateUpdateJsonAndActivate() throws Exception {
        Policy policy = aPolicyEntity(
                999L, "POL-AAAA1111", PolicyStatus.DRAFT,
                client, building, broker, currency,
                LocalDate.now().plusDays(2),
                LocalDate.now().plusDays(10),
                new BigDecimal("100.00"),
                new BigDecimal("100.00")
        );

        when(policyRepository.findById(999L)).thenReturn(Optional.of(policy));

        PolicyCalculationResult calc = new PolicyCalculationResult(
                new BigDecimal("120.00"),
                someAdjustments()
        );
        when(calculationService.calculate(policy.getBasePremium(), broker, building, policy.getStartDate()))
                .thenReturn(calc);

        when(objectMapper.writeValueAsString(calc.appliedAdjustments()))
                .thenReturn("[{\"source\":\"X\"}]");

        when(appliedAdjustmentRepository.save(any(PolicyAppliedAdjustment.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        when(policyRepository.save(any(Policy.class))).thenAnswer(inv -> inv.getArgument(0));
        when(policyMapper.toDto(any(Policy.class))).thenAnswer(inv -> aPolicyResponse(inv.getArgument(0)));

        PolicyResponseDTO res = policyService.activatePolicy(999L);

        assertEquals(PolicyStatus.ACTIVE, res.status());
        assertEquals(new BigDecimal("120.00"), res.finalPremium());

        verify(policyRepository).findById(999L);
        verify(calculationService).calculate(policy.getBasePremium(), broker, building, policy.getStartDate());
        verify(objectMapper).writeValueAsString(calc.appliedAdjustments());
        verify(appliedAdjustmentRepository).save(any(PolicyAppliedAdjustment.class));
        verify(policyRepository).save(policy);
        verify(policyMapper).toDto(policy);
    }

    @Tag("activate")
    @Tag("validation")
    @Test
    void activatePolicy_shouldThrow_whenNotDraft() {
        Policy policy = aPolicyEntity(
                1L, "POL-X", PolicyStatus.ACTIVE,
                client, building, broker, currency,
                LocalDate.now().plusDays(1), LocalDate.now().plusDays(2),
                new BigDecimal("100.00"), new BigDecimal("100.00")
        );

        when(policyRepository.findById(1L)).thenReturn(Optional.of(policy));

        assertThrows(BusinessException.class, () -> policyService.activatePolicy(1L));
        verify(policyRepository).findById(1L);
        verifyNoInteractions(calculationService, appliedAdjustmentRepository, objectMapper, policyMapper);
    }

    @Tag("activate")
    @Tag("validation")
    @Test
    void activatePolicy_shouldThrow_whenStartDateInPast() {
        Policy policy = aPolicyEntity(
                1L, "POL-X", PolicyStatus.DRAFT,
                client, building, broker, currency,
                LocalDate.now().minusDays(1), LocalDate.now().plusDays(2),
                new BigDecimal("100.00"), new BigDecimal("100.00")
        );

        when(policyRepository.findById(1L)).thenReturn(Optional.of(policy));

        assertThrows(BusinessException.class, () -> policyService.activatePolicy(1L));
        verify(policyRepository).findById(1L);
        verifyNoInteractions(calculationService, appliedAdjustmentRepository, objectMapper, policyMapper);
    }

    @Tag("activate")
    @Tag("validation")
    @Test
    void activatePolicy_shouldThrow_whenBrokerInactiveNow() {
        Broker inactive = aBroker(10L, BrokerStatus.INACTIVE, new BigDecimal("2.0000"));

        Policy policy = aPolicyEntity(
                1L, "POL-X", PolicyStatus.DRAFT,
                client, building, inactive, currency,
                LocalDate.now().plusDays(1), LocalDate.now().plusDays(2),
                new BigDecimal("100.00"), new BigDecimal("100.00")
        );

        when(policyRepository.findById(1L)).thenReturn(Optional.of(policy));

        assertThrows(BusinessException.class, () -> policyService.activatePolicy(1L));
        verify(policyRepository).findById(1L);
        verifyNoInteractions(calculationService, appliedAdjustmentRepository, objectMapper, policyMapper);
    }

    @Tag("activate")
    @Tag("validation")
    @Test
    void activatePolicy_shouldThrow_whenCurrencyInactiveNow() {
        Currency inactive = aCurrency(100L, "EUR", false);

        Policy policy = aPolicyEntity(
                1L, "POL-X", PolicyStatus.DRAFT,
                client, building, broker, inactive,
                LocalDate.now().plusDays(1), LocalDate.now().plusDays(2),
                new BigDecimal("100.00"), new BigDecimal("100.00")
        );

        when(policyRepository.findById(1L)).thenReturn(Optional.of(policy));

        assertThrows(BusinessException.class, () -> policyService.activatePolicy(1L));
        verify(policyRepository).findById(1L);
        verifyNoInteractions(calculationService, appliedAdjustmentRepository, objectMapper, policyMapper);
    }

    @Tag("activate")
    @Tag("validation")
    @Test
    void activatePolicy_shouldThrow_whenSerializationFails() throws Exception {
        Policy policy = aPolicyEntity(
                1L, "POL-X", PolicyStatus.DRAFT,
                client, building, broker, currency,
                LocalDate.now().plusDays(1), LocalDate.now().plusDays(2),
                new BigDecimal("100.00"), new BigDecimal("100.00")
        );
        when(policyRepository.findById(1L)).thenReturn(Optional.of(policy));

        PolicyCalculationResult calc = new PolicyCalculationResult(
                new BigDecimal("120.00"),
                someAdjustments()
        );
        when(calculationService.calculate(any(), any(), any(), any())).thenReturn(calc);

        when(objectMapper.writeValueAsString(any())).thenThrow(new RuntimeException("boom"));

        assertThrows(BusinessException.class, () -> policyService.activatePolicy(1L));
    }

    @Tag("activate")
    @Test
    void activatePolicy_shouldCreateAppliedAdjustmentRow_whenMissing() throws Exception {
        Policy policy = aPolicyEntity(
                999L, "POL-AAAA1111", PolicyStatus.DRAFT,
                client, building, broker, currency,
                LocalDate.now().plusDays(2),
                LocalDate.now().plusDays(10),
                new BigDecimal("100.00"),
                new BigDecimal("100.00")
        );
        policy.setAppliedAdjustment(null); // IMPORTANT -> paa == null

        when(policyRepository.findById(999L)).thenReturn(Optional.of(policy));

        PolicyCalculationResult calc = new PolicyCalculationResult(
                new BigDecimal("120.00"),
                someAdjustments()
        );
        when(calculationService.calculate(policy.getBasePremium(), broker, building, policy.getStartDate()))
                .thenReturn(calc);

        when(objectMapper.writeValueAsString(calc.appliedAdjustments()))
                .thenReturn("[{\"source\":\"X\"}]");

        when(appliedAdjustmentRepository.save(any(PolicyAppliedAdjustment.class)))
                .thenAnswer(inv -> inv.getArgument(0));

        when(policyRepository.save(any(Policy.class))).thenAnswer(inv -> inv.getArgument(0));
        when(policyMapper.toDto(any(Policy.class))).thenAnswer(inv -> aPolicyResponse(inv.getArgument(0)));

        PolicyResponseDTO res = policyService.activatePolicy(999L);

        assertEquals(PolicyStatus.ACTIVE, res.status());

        // verify id a new PolicyAppliedAdjustment was created and its policy was setted
        ArgumentCaptor<PolicyAppliedAdjustment> captor = ArgumentCaptor.forClass(PolicyAppliedAdjustment.class);
        verify(appliedAdjustmentRepository).save(captor.capture());
        assertNotNull(captor.getValue().getPolicy());
        assertEquals(policy, captor.getValue().getPolicy());
    }


    // ================= CANCEL =================

    @Tag("cancel")
    @Tag("happy-path")
    @Test
    void cancelPolicy_shouldCancelAndSetDefaultDate() {
        Policy policy = aPolicyEntity(
                1L, "POL-X", PolicyStatus.ACTIVE,
                client, building, broker, currency,
                LocalDate.now().plusDays(1), LocalDate.now().plusDays(2),
                new BigDecimal("100.00"), new BigDecimal("100.00")
        );
        when(policyRepository.findById(1L)).thenReturn(Optional.of(policy));
        when(policyRepository.save(any(Policy.class))).thenAnswer(inv -> inv.getArgument(0));
        when(policyMapper.toDto(any())).thenAnswer(inv -> aPolicyResponse(inv.getArgument(0)));

        PolicyCancelRequestDTO req = new PolicyCancelRequestDTO("  client asked  ", null);

        PolicyResponseDTO res = policyService.cancelPolicy(1L, req);

        assertEquals(PolicyStatus.CANCELLED, res.status());
        assertEquals(LocalDate.now(), policy.getCancellationDate());
        assertEquals("client asked", policy.getCancellationReason());

        verify(policyRepository).save(policy);
    }

    @Tag("cancel")
    @Tag("validation")
    @Test
    void cancelPolicy_shouldThrow_whenNotActive() {
        Policy policy = aPolicyEntity(
                1L, "POL-X", PolicyStatus.DRAFT,
                client, building, broker, currency,
                LocalDate.now().plusDays(1), LocalDate.now().plusDays(2),
                new BigDecimal("100.00"), new BigDecimal("100.00")
        );
        when(policyRepository.findById(1L)).thenReturn(Optional.of(policy));

        PolicyCancelRequestDTO req = new PolicyCancelRequestDTO("x", null);
        assertThrows(BusinessException.class, () -> policyService.cancelPolicy(1L, req));
        verifyNoMoreInteractions(policyRepository);
        verifyNoInteractions(policyMapper);
    }


    @Tag("cancel")
    @Test
    void cancelPolicy_shouldUseProvidedCancellationDate() {
        Policy policy = aPolicyEntity(
                1L, "POL-X", PolicyStatus.ACTIVE,
                client, building, broker, currency,
                LocalDate.now().plusDays(1), LocalDate.now().plusDays(2),
                new BigDecimal("100.00"), new BigDecimal("100.00")
        );
        when(policyRepository.findById(1L)).thenReturn(Optional.of(policy));
        when(policyRepository.save(any(Policy.class))).thenAnswer(inv -> inv.getArgument(0));
        when(policyMapper.toDto(any())).thenAnswer(inv -> aPolicyResponse(inv.getArgument(0)));

        LocalDate provided = LocalDate.of(2026, 1, 15);
        PolicyCancelRequestDTO req = new PolicyCancelRequestDTO("  reason  ", provided);

        PolicyResponseDTO res = policyService.cancelPolicy(1L, req);

        assertEquals(PolicyStatus.CANCELLED, res.status());
        assertEquals(provided, policy.getCancellationDate());
        assertEquals("reason", policy.getCancellationReason());
        verify(policyRepository).save(policy);
    }


    // ================= DETAILS =================

    @Tag("details")
    @Test
    void getPolicyDetails_shouldReturnAppliedAdjustmentsParsed() throws Exception {
        Policy policy = aPolicyEntity(
                1L, "POL-X", PolicyStatus.ACTIVE,
                client, building, broker, currency,
                LocalDate.now().plusDays(1), LocalDate.now().plusDays(2),
                new BigDecimal("100.00"), new BigDecimal("111.00")
        );
        PolicyAppliedAdjustment paa = aAppliedAdjustment(policy, "[{...}]");
        policy.setAppliedAdjustment(paa);

        when(policyRepository.findWithDetailsById(1L)).thenReturn(Optional.of(policy));

        AppliedAdjustmentDTO[] arr = new AppliedAdjustmentDTO[]{
                new AppliedAdjustmentDTO("FEE_CONFIGURATION", "FEE:1", new BigDecimal("1.0000"))
        };
        when(objectMapper.readValue("[{...}]", AppliedAdjustmentDTO[].class)).thenReturn(arr);

        PolicyDetailsResponseDTO res = policyService.getPolicyDetails(1L);

        assertNotNull(res);
        assertEquals(1L, res.id());
        assertEquals("POL-X", res.policyNumber());
        assertEquals(1, res.appliedAdjustments().size());
        assertEquals("FEE_CONFIGURATION", res.appliedAdjustments().get(0).source());
    }

    @Tag("details")
    @Test
    void getPolicyDetails_shouldReturnEmptyAppliedAdjustments_whenJsonInvalid() throws Exception {
        Policy policy = aPolicyEntity(
                1L, "POL-X", PolicyStatus.ACTIVE,
                client, building, broker, currency,
                LocalDate.now().plusDays(1), LocalDate.now().plusDays(2),
                new BigDecimal("100.00"), new BigDecimal("111.00")
        );
        policy.setAppliedAdjustment(aAppliedAdjustment(policy, "not-json"));

        when(policyRepository.findWithDetailsById(1L)).thenReturn(Optional.of(policy));
        when(objectMapper.readValue("not-json", AppliedAdjustmentDTO[].class)).thenThrow(new RuntimeException("bad"));

        PolicyDetailsResponseDTO res = policyService.getPolicyDetails(1L);
        assertNotNull(res);
        assertTrue(res.appliedAdjustments().isEmpty());
    }

    @Tag("details")
    @Test
    void getPolicyDetails_shouldReturnEmptyAppliedAdjustments_whenMissingRow() {
        Policy policy = aPolicyEntity(
                1L, "POL-X", PolicyStatus.ACTIVE,
                client, building, broker, currency,
                LocalDate.now().plusDays(1), LocalDate.now().plusDays(2),
                new BigDecimal("100.00"), new BigDecimal("111.00")
        );
        policy.setAppliedAdjustment(null);

        when(policyRepository.findWithDetailsById(1L)).thenReturn(Optional.of(policy));

        PolicyDetailsResponseDTO res = policyService.getPolicyDetails(1L);

        assertNotNull(res);
        assertTrue(res.appliedAdjustments().isEmpty());
        verifyNoInteractions(objectMapper);
    }


    @Tag("details")
    @Test
    void getPolicyDetails_shouldReturnEmptyAppliedAdjustments_whenJsonBlank() {
        Policy policy = aPolicyEntity(
                1L, "POL-X", PolicyStatus.ACTIVE,
                client, building, broker, currency,
                LocalDate.now().plusDays(1), LocalDate.now().plusDays(2),
                new BigDecimal("100.00"), new BigDecimal("111.00")
        );
        policy.setAppliedAdjustment(aAppliedAdjustment(policy, "   "));

        when(policyRepository.findWithDetailsById(1L)).thenReturn(Optional.of(policy));

        PolicyDetailsResponseDTO res = policyService.getPolicyDetails(1L);

        assertTrue(res.appliedAdjustments().isEmpty());
        verifyNoInteractions(objectMapper);
    }


}
