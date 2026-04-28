package org.example.insuranceapp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.insuranceapp.domain.Broker;
import org.example.insuranceapp.domain.building.Building;
import org.example.insuranceapp.domain.configuration.FeeConfiguration;
import org.example.insuranceapp.domain.configuration.RiskFactorConfiguration;
import org.example.insuranceapp.domain.enums.FeeType;
import org.example.insuranceapp.domain.enums.RiskIndicator;
import org.example.insuranceapp.repository.configuration.FeeConfigurationRepository;
import org.example.insuranceapp.repository.configuration.RiskFactorConfigurationRepository;
import org.example.insuranceapp.web.dto.policy.AppliedAdjustmentDTO;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class PolicyCalculationService {

    private static final String SOURCE_RISK_FEE = "RISK_FEE";
    private static final String CODE_RISK_FEE_PREFIX = "RISK_FEE:";
    private static final String CODE_RISK_FEE_INVALID = "RISK_FEE:INVALID_NAME";

    private static final BigDecimal ONE_HUNDRED = new BigDecimal("100");
    private static final int DIV_SCALE = 8;

    private final FeeConfigurationRepository feeRepo;
    private final RiskFactorConfigurationRepository riskRepo;

    public PolicyCalculationResult calculate(BigDecimal basePremium,
                                             Broker broker,
                                             Building building,
                                             LocalDate policyStartDate) {

        BigDecimal totalPct = BigDecimal.ZERO;
        List<AppliedAdjustmentDTO> applied = new ArrayList<>();

        totalPct = totalPct.add(applyBrokerCommission(broker, building, applied));
        totalPct = totalPct.add(applyFeeConfigurations(policyStartDate, building, applied));
        totalPct = totalPct.add(applyRiskFactorConfigurations(building, applied));

        BigDecimal finalPremium = calculateFinalPremium(basePremium, totalPct);
        return new PolicyCalculationResult(finalPremium, applied);
    }

    private BigDecimal applyBrokerCommission(Broker broker, Building building, List<AppliedAdjustmentDTO> applied) {
        if (broker.getCommissionPercentage() == null) {
            return BigDecimal.ZERO;
        }

        BigDecimal pct = broker.getCommissionPercentage();

        log.info("Broker commission applied to building {}: {}", building.getId(), pct);

        applied.add(new AppliedAdjustmentDTO(
                "BROKER_COMMISSION",
                "BROKER:" + broker.getId(),
                pct
        ));
        return pct;
    }

    private BigDecimal applyFeeConfigurations(LocalDate policyStartDate, Building building, List<AppliedAdjustmentDTO> applied) {
        List<FeeConfiguration> fees = feeRepo.findActiveValidAt(policyStartDate);

        Set<RiskIndicator> buildingRisks = Optional.ofNullable(building.getRiskIndicators())
                .orElse(Collections.emptySet());

        BigDecimal total = BigDecimal.ZERO;

        for (FeeConfiguration f : fees) {
            FeeApplicationDecision decision = decideFeeApplication(f, buildingRisks, building.getId());

            if (decision.shouldApply()) {
                log.info("Fee applied: id={}, type={}, name={}, pct={}",
                        f.getId(), f.getType(), f.getName(), f.getPercentage());

                total = total.add(f.getPercentage());
                applied.add(new AppliedAdjustmentDTO(
                        decision.source(),
                        decision.code(),
                        f.getPercentage()
                ));
            }
        }

        return total;
    }

    private FeeApplicationDecision decideFeeApplication(FeeConfiguration fee,
                                                        Set<RiskIndicator> buildingRisks,
                                                        Long buildingId) {

        boolean isRiskFee = fee.getType() == FeeType.RISK_ADJUSTMENT;

        if (!isRiskFee) {
            // global fee -> always applies
            return new FeeApplicationDecision(true, "FEE_CONFIGURATION", "FEE:" + fee.getId());
        }

        // risk fee -> only if building has that risk
        RiskIndicator indicator = parseRiskIndicatorSafe(fee.getName());

        if (indicator == null) {
            log.warn("Skipping RISK_ADJUSTMENT fee because name is not a valid RiskIndicator: feeId={}, name={}",
                    fee.getId(), fee.getName());
            return new FeeApplicationDecision(false, SOURCE_RISK_FEE, CODE_RISK_FEE_INVALID);
        }

        if (!buildingRisks.contains(indicator)) {
            log.info("Skipping RISK_ADJUSTMENT fee (building does not have risk): feeId={}, risk={}, buildingId={}",
                    fee.getId(), indicator, buildingId);
            return new FeeApplicationDecision(false, SOURCE_RISK_FEE, CODE_RISK_FEE_PREFIX + indicator.name());
        }

        return new FeeApplicationDecision(true, SOURCE_RISK_FEE, CODE_RISK_FEE_PREFIX + indicator.name());
    }

    private BigDecimal applyRiskFactorConfigurations(Building building, List<AppliedAdjustmentDTO> applied) {
        Long cityId = building.getCity().getId();
        Long countyId = building.getCity().getCounty().getId();
        Long countryId = building.getCity().getCounty().getCountry().getId();

        List<RiskFactorConfiguration> risks = riskRepo.findActiveMatching(
                building.getBuildingType(),
                cityId,
                countyId,
                countryId
        );

        BigDecimal total = BigDecimal.ZERO;

        for (RiskFactorConfiguration r : risks) {
            log.info("Risk factor applied: id={}, level={}, refId={}, buildingType={}, pct={}",
                    r.getId(), r.getLevel(), r.getReferenceId(), r.getBuildingType(), r.getAdjustmentPercentage());

            total = total.add(r.getAdjustmentPercentage());

            applied.add(new AppliedAdjustmentDTO(
                    "RISK_FACTOR",
                    buildRiskFactorCode(r),
                    r.getAdjustmentPercentage()
            ));
        }

        return total;
    }

    private String buildRiskFactorCode(RiskFactorConfiguration r) {
        return switch (r.getLevel()) {
            case BUILDING_TYPE -> "RISK:BUILDING_TYPE:" + r.getBuildingType().name();
            case CITY -> "RISK:CITY:" + r.getReferenceId();
            case COUNTY -> "RISK:COUNTY:" + r.getReferenceId();
            case COUNTRY -> "RISK:COUNTRY:" + r.getReferenceId();
            default -> {
                log.warn("Unhandled RiskLevel {} for riskFactorId={}", r.getLevel(), r.getId());
                yield "RISK:UNKNOWN:" + r.getId();
            }
        };
    }

    private BigDecimal calculateFinalPremium(BigDecimal basePremium, BigDecimal totalPct) {
        BigDecimal multiplier = BigDecimal.ONE.add(
                totalPct.divide(ONE_HUNDRED, DIV_SCALE, RoundingMode.HALF_UP)
        );
        return basePremium.multiply(multiplier).setScale(2, RoundingMode.HALF_UP);
    }

    private RiskIndicator parseRiskIndicatorSafe(String name) {
        if (name == null) return null;

        String trimmed = name.trim().toUpperCase();
        if (trimmed.isBlank()) return null;

        try {
            return RiskIndicator.valueOf(trimmed);
        } catch (IllegalArgumentException ex) {
            return null;
        }
    }

    private record FeeApplicationDecision(boolean shouldApply, String source, String code) {
    }
}
