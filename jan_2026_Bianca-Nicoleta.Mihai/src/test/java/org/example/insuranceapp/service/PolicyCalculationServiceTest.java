package org.example.insuranceapp.service;

import org.example.insuranceapp.domain.Broker;
import org.example.insuranceapp.domain.building.Building;
import org.example.insuranceapp.domain.configuration.FeeConfiguration;
import org.example.insuranceapp.domain.configuration.RiskFactorConfiguration;
import org.example.insuranceapp.domain.enums.BuildingType;
import org.example.insuranceapp.domain.enums.FeeType;
import org.example.insuranceapp.domain.enums.RiskIndicator;
import org.example.insuranceapp.domain.enums.RiskLevel;
import org.example.insuranceapp.domain.geography.City;
import org.example.insuranceapp.domain.geography.County;
import org.example.insuranceapp.domain.geography.Country;
import org.example.insuranceapp.repository.configuration.FeeConfigurationRepository;
import org.example.insuranceapp.repository.configuration.RiskFactorConfigurationRepository;
import org.example.insuranceapp.service.impl.PolicyCalculationResult;
import org.example.insuranceapp.service.impl.PolicyCalculationService;
import org.example.insuranceapp.web.dto.policy.AppliedAdjustmentDTO;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

import static org.example.insuranceapp.util.BuildingTestDataFactory.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PolicyCalculationServiceTest {

    @Mock
    private FeeConfigurationRepository feeRepo;

    @Mock
    private RiskFactorConfigurationRepository riskRepo;

    @InjectMocks
    private PolicyCalculationService service;

    private Broker broker;
    private Building building;
    private LocalDate startDate;

    @BeforeEach
    void setUp(TestInfo testInfo) {
        startDate = LocalDate.of(2026, 2, 10);

        broker = new Broker();
        broker.setId(10L);
        broker.setCommissionPercentage(new BigDecimal("2.0000"));

        building = buildBuildingFromFactoryWithGeography(
                20L,
                BuildingType.RESIDENTIAL,
                Set.of(RiskIndicator.FIRE_RISK, RiskIndicator.EARTHQUAKE_ZONE),
                1L, 5L, 10L
        );

        if (testInfo.getTags().contains("happy-path")) {
            mockHappyPath();
        }
        if (testInfo.getTags().contains("risk-fee-skip")) {
            mockRiskFeeSkip();
        }
        if (testInfo.getTags().contains("invalid-risk-fee")) {
            mockInvalidRiskFeeName();
        }
        if (testInfo.getTags().contains("no-fees-no-risks")) {
            mockNoFeesNoRisks();
        }
    }

    // -------------------- MOCK  --------------------

    private void mockHappyPath() {
        // fees valid at date:
        //  - global ADMIN_FEE 1%
        //  - RISK_ADJUSTMENT for EARTHQUAKE_ZONE 3% (building has it)
        when(feeRepo.findActiveValidAt(startDate)).thenReturn(List.of(
                aFee(1L, "Admin fee", FeeType.ADMIN_FEE, "1.0000"),
                aFee(2L, "EARTHQUAKE_ZONE", FeeType.RISK_ADJUSTMENT, "3.0000")
        ));

        // risk factor config matching geo/type: CITY +5%
        when(riskRepo.findActiveMatching(BuildingType.RESIDENTIAL, 10L, 5L, 1L)).thenReturn(List.of(
                aRisk(100L, RiskLevel.CITY, 10L, null, "5.0000")
        ));
    }

    private void mockRiskFeeSkip() {
        // building risks: FIRE_RISK + EARTHQUAKE_ZONE
        // fee: FLOOD_ZONE -> should skip
        when(feeRepo.findActiveValidAt(startDate)).thenReturn(List.of(
                aFee(1L, "FLOOD_ZONE", FeeType.RISK_ADJUSTMENT, "10.0000")
        ));

        when(riskRepo.findActiveMatching(BuildingType.RESIDENTIAL, 10L, 5L, 1L))
                .thenReturn(List.of());
    }

    private void mockInvalidRiskFeeName() {
        when(feeRepo.findActiveValidAt(startDate)).thenReturn(List.of(
                aFee(1L, "NOT_A_RISK", FeeType.RISK_ADJUSTMENT, "10.0000")
        ));
        when(riskRepo.findActiveMatching(BuildingType.RESIDENTIAL, 10L, 5L, 1L))
                .thenReturn(List.of());
    }

    private void mockNoFeesNoRisks() {
        when(feeRepo.findActiveValidAt(startDate)).thenReturn(List.of());
        when(riskRepo.findActiveMatching(BuildingType.RESIDENTIAL, 10L, 5L, 1L))
                .thenReturn(List.of());
    }

    // -------------------- TESTS --------------------

    @Tag("happy-path")
    @Test
    void calculate_shouldApplyBrokerCommission_globalFee_riskFee_andRiskFactor() {
        BigDecimal base = new BigDecimal("100.00");

        PolicyCalculationResult result = service.calculate(base, broker, building, startDate);

        // totalPct = broker 2 + admin 1 + earthquake 3 + city risk 5 = 11%
        // final = 100 * 1.11 = 111.00
        assertEquals(new BigDecimal("111.00"), result.finalPremium());

        List<AppliedAdjustmentDTO> applied = result.appliedAdjustments();
        assertNotNull(applied);
        assertEquals(4, applied.size());

        assertTrue(applied.stream().anyMatch(a ->
                a.source().equals("BROKER_COMMISSION")
                        && a.code().equals("BROKER:10")
                        && a.percentage().compareTo(new BigDecimal("2.0000")) == 0
        ));

        assertTrue(applied.stream().anyMatch(a ->
                a.source().equals("FEE_CONFIGURATION")
                        && a.code().equals("FEE:1")
                        && a.percentage().compareTo(new BigDecimal("1.0000")) == 0
        ));

        assertTrue(applied.stream().anyMatch(a ->
                a.source().equals("RISK_FEE")
                        && a.code().equals("RISK_FEE:EARTHQUAKE_ZONE")
                        && a.percentage().compareTo(new BigDecimal("3.0000")) == 0
        ));

        assertTrue(applied.stream().anyMatch(a ->
                a.source().equals("RISK_FACTOR")
                        && a.code().equals("RISK:CITY:10")
                        && a.percentage().compareTo(new BigDecimal("5.0000")) == 0
        ));

        verify(feeRepo).findActiveValidAt(startDate);
        verify(riskRepo).findActiveMatching(BuildingType.RESIDENTIAL, 10L, 5L, 1L);
        verifyNoMoreInteractions(feeRepo, riskRepo);
    }

    @Tag("risk-fee-skip")
    @Test
    void calculate_shouldSkipRiskFee_whenBuildingDoesNotHaveThatRisk() {
        BigDecimal base = new BigDecimal("100.00");

        PolicyCalculationResult result = service.calculate(base, broker, building, startDate);

        // only broker 2% => 102.00
        assertEquals(new BigDecimal("102.00"), result.finalPremium());
        assertEquals(1, result.appliedAdjustments().size());
        assertTrue(result.appliedAdjustments().stream().allMatch(a -> a.source().equals("BROKER_COMMISSION")));
    }

    @Tag("invalid-risk-fee")
    @Test
    void calculate_shouldSkipRiskFee_whenFeeNameInvalid() {
        BigDecimal base = new BigDecimal("100.00");

        PolicyCalculationResult result = service.calculate(base, broker, building, startDate);

        // only broker 2% => 102.00
        assertEquals(new BigDecimal("102.00"), result.finalPremium());
        assertEquals(1, result.appliedAdjustments().size());
    }

    @Tag("no-fees-no-risks")
    @Test
    void calculate_shouldReturnBasePlusBroker_whenNoFeesAndNoRiskFactors() {
        BigDecimal base = new BigDecimal("200.00");

        PolicyCalculationResult result = service.calculate(base, broker, building, startDate);

        // broker 2% => 204.00
        assertEquals(new BigDecimal("204.00"), result.finalPremium());
        assertEquals(1, result.appliedAdjustments().size());
    }

    @Test
    void calculate_shouldNotFail_whenBuildingRiskIndicatorsNull() {
        Building b = buildBuildingFromFactoryWithGeography(
                20L,
                BuildingType.RESIDENTIAL,
                null, // NULL risks
                1L, 5L, 10L
        );

        when(feeRepo.findActiveValidAt(startDate)).thenReturn(List.of(
                aFee(1L, "EARTHQUAKE_ZONE", FeeType.RISK_ADJUSTMENT, "10.0000")
        ));
        when(riskRepo.findActiveMatching(BuildingType.RESIDENTIAL, 10L, 5L, 1L)).thenReturn(List.of());

        BigDecimal base = new BigDecimal("100.00");
        PolicyCalculationResult result = service.calculate(base, broker, b, startDate);

        // risk fee should be skipped (null risks => treated as empty), only broker 2%
        assertEquals(new BigDecimal("102.00"), result.finalPremium());
        assertEquals(1, result.appliedAdjustments().size());
    }

    @Test
    void calculate_shouldReturnBase_whenBrokerCommissionNull_andNoFeesNoRisks() {
        // broker without commission
        broker.setCommissionPercentage(null);

        when(feeRepo.findActiveValidAt(startDate)).thenReturn(List.of());
        when(riskRepo.findActiveMatching(BuildingType.RESIDENTIAL, 10L, 5L, 1L)).thenReturn(List.of());

        BigDecimal base = new BigDecimal("100.00");
        PolicyCalculationResult result = service.calculate(base, broker, building, startDate);

        assertEquals(new BigDecimal("100.00"), result.finalPremium());
        assertTrue(result.appliedAdjustments().isEmpty());
    }

    @Test
    void calculate_shouldApplyRiskFactor_forBuildingType() {
        when(feeRepo.findActiveValidAt(startDate)).thenReturn(List.of());

        when(riskRepo.findActiveMatching(BuildingType.RESIDENTIAL, 10L, 5L, 1L)).thenReturn(List.of(
                aRisk(3L, RiskLevel.BUILDING_TYPE, null, BuildingType.RESIDENTIAL, "4.0000")
        ));

        PolicyCalculationResult result = service.calculate(new BigDecimal("100.00"), broker, building, startDate);

        // broker 2% + buildingType 4% = 6% => 106.00
        assertEquals(new BigDecimal("106.00"), result.finalPremium());

        assertTrue(result.appliedAdjustments().stream().anyMatch(a ->
                a.source().equals("RISK_FACTOR") && a.code().equals("RISK:BUILDING_TYPE:RESIDENTIAL")
        ));
    }

    @Test
    void calculate_shouldSkipRiskFee_whenFeeNameNull_orBlank() {
        when(feeRepo.findActiveValidAt(startDate)).thenReturn(List.of(
                aFee(1L, null, FeeType.RISK_ADJUSTMENT, "10.0000"),
                aFee(2L, "   ", FeeType.RISK_ADJUSTMENT, "10.0000")
        ));
        when(riskRepo.findActiveMatching(BuildingType.RESIDENTIAL, 10L, 5L, 1L)).thenReturn(List.of());

        BigDecimal base = new BigDecimal("100.00");
        PolicyCalculationResult result = service.calculate(base, broker, building, startDate);

        // only broker 2% => 102.00
        assertEquals(new BigDecimal("102.00"), result.finalPremium());
        assertEquals(1, result.appliedAdjustments().size());
        assertTrue(result.appliedAdjustments().stream().allMatch(a -> a.source().equals("BROKER_COMMISSION")));
    }

    @Test
    void calculate_shouldApplyRiskFactors_forCounty_andCountry() {
        when(feeRepo.findActiveValidAt(startDate)).thenReturn(List.of()); // fără fees

        when(riskRepo.findActiveMatching(BuildingType.RESIDENTIAL, 10L, 5L, 1L)).thenReturn(List.of(
                aRisk(1L, RiskLevel.COUNTY, 5L, null, "2.0000"),
                aRisk(2L, RiskLevel.COUNTRY, 1L, null, "3.0000")
        ));

        BigDecimal base = new BigDecimal("100.00");
        PolicyCalculationResult result = service.calculate(base, broker, building, startDate);

        // broker 2% + county 2% + country 3% = 7% => 107.00
        assertEquals(new BigDecimal("107.00"), result.finalPremium());

        assertTrue(result.appliedAdjustments().stream().anyMatch(a ->
                a.source().equals("RISK_FACTOR") && a.code().equals("RISK:COUNTY:5")
        ));
        assertTrue(result.appliedAdjustments().stream().anyMatch(a ->
                a.source().equals("RISK_FACTOR") && a.code().equals("RISK:COUNTRY:1")
        ));
    }


    // -------------------- HELPERS --------------------

    private FeeConfiguration aFee(Long id, String name, FeeType type, String pct) {
        FeeConfiguration f = new FeeConfiguration();
        f.setId(id);
        f.setName(name);
        f.setType(type);
        f.setPercentage(new BigDecimal(pct));
        f.setActive(true);
        return f;
    }

    private RiskFactorConfiguration aRisk(Long id,
                                          RiskLevel level,
                                          Long referenceId,
                                          BuildingType buildingType,
                                          String pct) {
        RiskFactorConfiguration r = new RiskFactorConfiguration();
        r.setId(id);
        r.setLevel(level);
        r.setReferenceId(referenceId);
        r.setBuildingType(buildingType);
        r.setAdjustmentPercentage(new BigDecimal(pct));
        r.setActive(true);
        return r;
    }

    private Building buildBuildingFromFactoryWithGeography(Long buildingId,
                                                           BuildingType buildingType,
                                                           Set<RiskIndicator> risks,
                                                           Long countryId,
                                                           Long countyId,
                                                           Long cityId) {

        var req = aValidBuildingRequest();

        Country country = new Country();
        country.setId(countryId);
        country.setName("Romania");

        County county = new County();
        county.setId(countyId);
        county.setName("Cluj");
        county.setCountry(country);

        City city = new City();
        city.setId(cityId);
        city.setName("Cluj-Napoca");
        city.setCounty(county);

        var client = new org.example.insuranceapp.domain.client.Client();
        client.setId(1L);
        client.setName("Ion");

        Building b = aBuildingEntity(buildingId, client, city, req);

        b.setBuildingType(buildingType);
        b.setRiskIndicators(risks);

        return b;
    }
}
