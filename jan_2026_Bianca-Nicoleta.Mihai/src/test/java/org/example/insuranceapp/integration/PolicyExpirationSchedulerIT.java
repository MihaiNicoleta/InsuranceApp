package org.example.insuranceapp.integration;

import jakarta.persistence.EntityManager;
import org.example.insuranceapp.domain.enums.PolicyStatus;
import org.example.insuranceapp.domain.geography.City;
import org.example.insuranceapp.domain.policy.Policy;
import org.example.insuranceapp.repository.policy.PolicyRepository;
import org.example.insuranceapp.scheduler.PolicyExpirationScheduler;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class PolicyExpirationSchedulerIT extends TestFlowBase {

    @Autowired
    private PolicyRepository policyRepository;

    @Autowired
    private PolicyExpirationScheduler scheduler;

    @Autowired
    private EntityManager entityManager;

    @Test
    @Transactional
    void activePolicyWithEndDateInPast_shouldBecomeExpired() throws Exception {
        City city = cityRepository.findByNameIgnoreCase("Cluj-Napoca").orElseThrow();

        // 1) create broker
        MvcResult brokerRes = mockMvc.perform(post("/admin/brokers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBrokerBody(
                                "BR-EXP-1",
                                "Broker Exp 1",
                                "broker.exp1@example.com",
                                "0711112222",
                                "ACTIVE",
                                10.0000
                        )))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andReturn();
        long brokerId = readLongField(brokerRes, "id");

        // 2) create currency
        MvcResult currencyRes = mockMvc.perform(post("/admin/currencies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createCurrencyBody(
                                "XEB",
                                "Test Currency XEB",
                                1.000000,
                                true
                        )))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andReturn();
        long currencyId = readLongField(currencyRes, "id");

        // 3) create client
        MvcResult clientRes = mockMvc.perform(post("/brokers/clients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createClientBody(
                                "INDIVIDUAL",
                                "Exp Client",
                                "2222222222222",
                                "exp.client@example.com",
                                "0722000002",
                                "Str Exp 1"
                        )))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andReturn();
        long clientId = readLongField(clientRes, "id");
        assertTrue(clientRepository.existsById(clientId));

        // 4) create building
        MvcResult buildingRes = mockMvc.perform(post("/brokers/clients/{id}/buildings", clientId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createBuildingBody(
                                city.getId(),
                                "Str Exp",
                                "1",
                                2010,
                                "RESIDENTIAL",
                                2,
                                80.0,
                                120000,
                                List.of("FIRE_RISK")
                        )))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andReturn();
        long buildingId = readLongField(buildingRes, "id");
        assertTrue(buildingRepository.existsById(buildingId));

        // i need an ACTIVE policy that is already expired by endDate < today,
        // but must keep endDate >= startDate (DB check constraint).
        LocalDate startDate = LocalDate.now().minusDays(10);
        LocalDate endDate = LocalDate.now().minusDays(1); // expired, but still >= startDate

        // 5) create draft policy (API allows past start date on create in your app)
        MvcResult draftRes = mockMvc.perform(post("/brokers/policies")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(createPolicyBody(
                                clientId,
                                buildingId,
                                brokerId,
                                currencyId,
                                100.00,
                                startDate.toString(),
                                endDate.toString()
                        )))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.status").value("DRAFT"))
                .andReturn();

        long policyId = readLongField(draftRes, "id");
        assertTrue(policyRepository.existsById(policyId));

        // 6) Make it ACTIVE directly in DB (because activate endpoint forbids startDate in past)
        Policy p = policyRepository.findById(policyId).orElseThrow();
        assertEquals(PolicyStatus.DRAFT, p.getStatus());

        p.setStatus(PolicyStatus.ACTIVE);
        policyRepository.save(p);

        entityManager.flush();
        entityManager.clear();

        Policy before = policyRepository.findById(policyId).orElseThrow();
        assertEquals(PolicyStatus.ACTIVE, before.getStatus());
        assertTrue(before.getEndDate().isBefore(LocalDate.now()));

        // 7) Run scheduler manually
        scheduler.expirePoliciesDaily();

        entityManager.flush();
        entityManager.clear();

        // 8) Assert it becomes EXPIRED
        Policy after = policyRepository.findById(policyId).orElseThrow();
        assertEquals(PolicyStatus.EXPIRED, after.getStatus());
    }
}
