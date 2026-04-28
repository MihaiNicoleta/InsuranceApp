package org.example.insuranceapp.integration;

import org.example.insuranceapp.repository.building.BuildingRepository;
import org.example.insuranceapp.repository.client.ClientRepository;
import org.example.insuranceapp.repository.currency.CurrencyRepository;
import org.example.insuranceapp.repository.geography.CityRepository;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.springframework.test.annotation.DirtiesContext.ClassMode.AFTER_CLASS;

@Tag("integration")
@Tag("flow")
@ActiveProfiles("test")
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@DirtiesContext(classMode = AFTER_CLASS)
@Testcontainers
public abstract class TestFlowBase {

    @Autowired
    protected MockMvc mockMvc;
    @Autowired
    protected ObjectMapper objectMapper;

    @Autowired
    protected ClientRepository clientRepository;
    @Autowired
    protected BuildingRepository buildingRepository;
    @Autowired
    protected CityRepository cityRepository;
    @Autowired
    protected CurrencyRepository currencyRepository;

    @Container
    static PostgreSQLContainer<?> postgres =
            new PostgreSQLContainer<>("postgres:16-alpine")
                    .withDatabaseName("insurance_test")
                    .withUsername("test")
                    .withPassword("test");

    @DynamicPropertySource
    static void datasourceProps(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    protected String toJson(Map<String, Object> body) throws Exception {
        return objectMapper.writeValueAsString(body);
    }

    protected String createClientBody(
            String clientType,
            String name,
            String identifier,
            String email,
            String phone,
            String addressLine
    ) throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("clientType", clientType);
        body.put("name", name);
        body.put("identifier", identifier);
        body.put("email", email);
        body.put("phone", phone);
        body.put("addressLine", addressLine);
        return toJson(body);
    }

    protected String createBuildingBody(
            Long cityId,
            String street,
            String number,
            Integer constructionYear,
            String buildingType,
            Integer floors,
            Number surfaceArea,
            Number insuredValue,
            List<String> riskIndicators
    ) throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("cityId", cityId);
        body.put("street", street);
        body.put("number", number);
        body.put("constructionYear", constructionYear);
        body.put("buildingType", buildingType);
        body.put("floors", floors);
        body.put("surfaceArea", surfaceArea);
        body.put("insuredValue", insuredValue);
        body.put("riskIndicators", riskIndicators);
        return toJson(body);
    }
    // ================= EXTRA helpers for new flows (Broker/Currency/Policy) =================

    protected String createBrokerBody(
            String brokerCode,
            String name,
            String email,
            String phone,
            String status,              // "ACTIVE"
            Number commissionPercentage // can be null
    ) throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("brokerCode", brokerCode);
        body.put("name", name);
        body.put("email", email);
        body.put("phone", phone);
        body.put("status", status);
        body.put("commissionPercentage", commissionPercentage);
        return toJson(body);
    }

    protected String createCurrencyBody(
            String code,
            String name,
            Number exchangeRateToBase,
            Boolean isActive
    ) throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("code", code);
        body.put("name", name);
        body.put("exchangeRateToBase", exchangeRateToBase);
        body.put("isActive", isActive);
        return toJson(body);
    }

    protected String createPolicyBody(
            Long clientId,
            Long buildingId,
            Long brokerId,
            Long currencyId,
            Number basePremium,
            String startDate, // "2026-02-10"
            String endDate    // "2026-03-10"
    ) throws Exception {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("clientId", clientId);
        body.put("buildingId", buildingId);
        body.put("brokerId", brokerId);
        body.put("currencyId", currencyId);
        body.put("basePremium", basePremium);
        body.put("startDate", startDate);
        body.put("endDate", endDate);
        return toJson(body);
    }


    protected long readLongField(MvcResult result, String fieldName) throws Exception {
        JsonNode node = objectMapper.readTree(result.getResponse().getContentAsString());
        return node.get(fieldName).asLong();
    }
}
