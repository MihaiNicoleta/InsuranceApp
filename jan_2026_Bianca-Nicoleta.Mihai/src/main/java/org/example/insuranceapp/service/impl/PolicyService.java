package org.example.insuranceapp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.example.insuranceapp.domain.currency.Currency;
import org.example.insuranceapp.domain.Broker;
import org.example.insuranceapp.domain.building.Building;
import org.example.insuranceapp.domain.client.Client;
import org.example.insuranceapp.domain.enums.BrokerStatus;
import org.example.insuranceapp.domain.enums.PolicyStatus;
import org.example.insuranceapp.domain.policy.Policy;
import org.example.insuranceapp.domain.policy.PolicyAppliedAdjustment;
import org.example.insuranceapp.error.BusinessException;
import org.example.insuranceapp.error.ErrorCode;
import org.example.insuranceapp.error.ErrorModel;
import org.example.insuranceapp.mapper.PolicyMapper;
import org.example.insuranceapp.repository.broker.BrokerRepository;
import org.example.insuranceapp.repository.building.BuildingRepository;
import org.example.insuranceapp.repository.client.ClientRepository;
import org.example.insuranceapp.repository.currency.CurrencyRepository;
import org.example.insuranceapp.repository.policy.PolicyAppliedAdjustmentRepository;
import org.example.insuranceapp.repository.policy.PolicyRepository;
import org.example.insuranceapp.service.IPolicyService;
import org.example.insuranceapp.web.dto.policy.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDate;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class PolicyService implements IPolicyService {

    private final PolicyRepository policyRepository;
    private final PolicyAppliedAdjustmentRepository appliedAdjustmentRepository;

    private final ClientRepository clientRepository;
    private final BuildingRepository buildingRepository;
    private final BrokerRepository brokerRepository;
    private final CurrencyRepository currencyRepository;

    private final PolicyCalculationService calculationService;
    private final PolicyMapper policyMapper;
    private final ObjectMapper objectMapper;

    @Override
    public PolicyResponseDTO createDraftPolicy(PolicyCreateRequestDTO request) {

        // 1) validate period
        if (!request.startDate().isBefore(request.endDate())) {
            throw new BusinessException(List.of(new ErrorModel(ErrorCode.INVALID_POLICY_PERIOD)));
        }

        Client client = clientRepository.findById(request.clientId())
                .orElseThrow(() -> new BusinessException(List.of(new ErrorModel(ErrorCode.CLIENT_NOT_FOUND))));

        Building building = buildingRepository.findWithGeographyById(request.buildingId())
                .orElseThrow(() -> new BusinessException(List.of(new ErrorModel(ErrorCode.BUILDING_NOT_FOUND))));

        if (!building.getOwner().getId().equals(client.getId())) {
            throw new BusinessException(List.of(new ErrorModel(ErrorCode.BUILDING_NOT_OWNED_BY_CLIENT)));
        }

        Broker broker = brokerRepository.findById(request.brokerId())
                .orElseThrow(() -> new BusinessException(List.of(new ErrorModel(ErrorCode.BROKER_NOT_FOUND))));

        if (broker.getStatus() == BrokerStatus.INACTIVE) {
            throw new BusinessException(List.of(new ErrorModel(ErrorCode.BROKER_INACTIVE)));
        }

        Currency currency = currencyRepository.findById(request.currencyId())
                .orElseThrow(() -> new BusinessException(List.of(new ErrorModel(ErrorCode.CURRENCY_NOT_FOUND))));

        if (!currency.getIsActive()) {
            throw new BusinessException(List.of(new ErrorModel(ErrorCode.CURRENCY_INACTIVE)));
        }

        // 2) create policy
        Policy policy = new Policy();
        policy.setPolicyNumber(generatePolicyNumber());
        policy.setClient(client);
        policy.setBuilding(building);
        policy.setBroker(broker);
        policy.setCurrency(currency);
        policy.setStatus(PolicyStatus.DRAFT);
        policy.setStartDate(request.startDate());
        policy.setEndDate(request.endDate());
        policy.setBasePremium(request.basePremium());

        // 3) calculate
        PolicyCalculationResult calc = calculationService.calculate(
                request.basePremium(), broker, building, request.startDate()
        );
        policy.setFinalPremium(calc.finalPremium());

        // 4) save policy first (needs id)
        Policy saved = policyRepository.save(policy);

        // 5) store adjustments JSON in separate table
        String json = toJson(calc.appliedAdjustments());

        PolicyAppliedAdjustment paa = new PolicyAppliedAdjustment();
        paa.setPolicy(saved);
        paa.setAdjustmentsJson(json);
        appliedAdjustmentRepository.save(paa);

        log.info("Draft policy created: id={}, number={}, clientId={}, buildingId={}, brokerId={}, base={}, final={}",
                saved.getId(), saved.getPolicyNumber(), client.getId(), building.getId(), broker.getId(),
                saved.getBasePremium(), saved.getFinalPremium()
        );

        return policyMapper.toDto(saved);
    }

    @Override
    public PolicyResponseDTO activatePolicy(Long policyId) {
        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new BusinessException(List.of(new ErrorModel(ErrorCode.POLICY_NOT_FOUND))));

        if (policy.getStatus() != PolicyStatus.DRAFT) {
            throw new BusinessException(List.of(new ErrorModel(ErrorCode.INVALID_POLICY_STATUS_TRANSITION)));
        }

        if (policy.getStartDate().isBefore(LocalDate.now())) {
            throw new BusinessException(List.of(new ErrorModel(ErrorCode.POLICY_START_DATE_IN_PAST)));
        }

        // re-check broker status (broker could be deactivated after draft and you cant activate a policy without a broker)
        Broker broker = policy.getBroker();
        if (broker.getStatus() == BrokerStatus.INACTIVE) {
            throw new BusinessException(List.of(new ErrorModel(ErrorCode.BROKER_INACTIVE)));
        }

        // re-check currency active (currency could be deactivated after draft so you cant have a new active policy without a currency)
        Currency currency = policy.getCurrency();
        if (!currency.getIsActive()) {
            throw new BusinessException(List.of(new ErrorModel(ErrorCode.CURRENCY_INACTIVE)));
        }

        // recalculate premium at activation time using current active fees/risk factors
        PolicyCalculationResult calc = calculationService.calculate(
                policy.getBasePremium(),
                broker,
                policy.getBuilding(),
                policy.getStartDate()
        );
        policy.setFinalPremium(calc.finalPremium());

        String json = toJson(calc.appliedAdjustments());
        PolicyAppliedAdjustment paa = policy.getAppliedAdjustment();
        if (paa == null) {
            paa = new PolicyAppliedAdjustment();
            paa.setPolicy(policy);
        }
        paa.setAdjustmentsJson(json);
        appliedAdjustmentRepository.save(paa);

        policy.setStatus(PolicyStatus.ACTIVE);
        Policy saved = policyRepository.save(policy);

        log.info("Policy activated: id={}, number={}, finalPremium={}",
                saved.getId(), saved.getPolicyNumber(), saved.getFinalPremium());

        return policyMapper.toDto(saved);
    }


    @Override
    public PolicyResponseDTO cancelPolicy(Long policyId, PolicyCancelRequestDTO request) {
        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new BusinessException(List.of(new ErrorModel(ErrorCode.POLICY_NOT_FOUND))));

        if (policy.getStatus() != PolicyStatus.ACTIVE) {
            throw new BusinessException(List.of(new ErrorModel(ErrorCode.ONLY_ACTIVE_POLICY_CAN_BE_CANCELLED)));
        }

        LocalDate cancelDate = request.cancellationDate() != null ? request.cancellationDate() : LocalDate.now();

        policy.setStatus(PolicyStatus.CANCELLED);
        policy.setCancellationReason(request.reason().trim());
        policy.setCancellationDate(cancelDate);

        Policy saved = policyRepository.save(policy);

        log.info("Policy cancelled: id={}, number={}, cancelDate={}", saved.getId(), saved.getPolicyNumber(), cancelDate);
        return policyMapper.toDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public PolicyDetailsResponseDTO getPolicyDetails(Long policyId) {
        Policy policy = policyRepository.findWithDetailsById(policyId)
                .orElseThrow(() -> new BusinessException(List.of(new ErrorModel(ErrorCode.POLICY_NOT_FOUND))));

        List<AppliedAdjustmentDTO> applied = parseAdjustments(policy);

        return new PolicyDetailsResponseDTO(
                policy.getId(),
                policy.getPolicyNumber(),
                policy.getStatus(),

                policy.getClient().getId(),
                policy.getClient().getName(),

                policy.getBroker().getId(),
                policy.getBroker().getBrokerCode(),
                policy.getBroker().getName(),

                policy.getBuilding().getId(),
                policy.getBuilding().getStreet(),
                policy.getBuilding().getNumber(),
                policy.getBuilding().getBuildingType().name(),
                policy.getBuilding().getCity().getId(),
                policy.getBuilding().getCity().getName(),
                policy.getBuilding().getCity().getCounty().getId(),
                policy.getBuilding().getCity().getCounty().getName(),
                policy.getBuilding().getCity().getCounty().getCountry().getId(),
                policy.getBuilding().getCity().getCounty().getCountry().getName(),

                policy.getCurrency().getId(),
                policy.getCurrency().getCode(),

                policy.getBasePremium(),
                policy.getFinalPremium(),

                policy.getStartDate(),
                policy.getEndDate(),

                policy.getCancellationDate(),
                policy.getCancellationReason(),

                applied
        );
    }

    @Override
    @Transactional(readOnly = true)
    public Page<PolicyResponseDTO> listPolicies(Long clientId, Long brokerId, PolicyStatus status,
                                                LocalDate startDate, LocalDate endDate, Pageable pageable) {

        return policyRepository
                .findAllFiltered(clientId, brokerId, status, startDate, endDate, pageable)
                .map(policyMapper::toDto);

    }

    // ================= helpers =================


    private String generatePolicyNumber() {
        return "POL-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }

    private String toJson(List<AppliedAdjustmentDTO> adjustments) {
        try {
            return objectMapper.writeValueAsString(adjustments);
        } catch (Exception e) {
            log.error("Failed to serialize applied adjustments", e);
            throw new BusinessException(
                    List.of(new ErrorModel(ErrorCode.APPLIED_ADJUSTMENTS_SERIALIZATION_FAILED))
            );
        }
    }


    private List<AppliedAdjustmentDTO> parseAdjustments(Policy policy) {
        if (policy.getAppliedAdjustment() == null) return List.of();

        String json = policy.getAppliedAdjustment().getAdjustmentsJson();
        if (json == null || json.isBlank()) return List.of();

        try {
            AppliedAdjustmentDTO[] arr = objectMapper.readValue(json, AppliedAdjustmentDTO[].class);
            return Arrays.stream(arr)
                    .map(a -> new AppliedAdjustmentDTO(a.source(), a.code(), a.percentage()))
                    .toList();
        } catch (Exception e) {
            log.warn("Failed to parse applied adjustments JSON for policyId={}", policy.getId(), e);
            return List.of();
        }
    }
}
