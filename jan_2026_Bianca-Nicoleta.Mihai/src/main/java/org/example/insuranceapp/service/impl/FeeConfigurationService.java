package org.example.insuranceapp.service.impl;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.insuranceapp.domain.configuration.FeeConfiguration;
import org.example.insuranceapp.domain.enums.FeeType;
import org.example.insuranceapp.domain.enums.RiskIndicator;
import org.example.insuranceapp.error.BusinessException;
import org.example.insuranceapp.error.ErrorCode;
import org.example.insuranceapp.error.ErrorModel;
import org.example.insuranceapp.mapper.FeeConfigurationMapper;
import org.example.insuranceapp.repository.configuration.FeeConfigurationRepository;
import org.example.insuranceapp.service.IFeeConfigurationService;
import org.example.insuranceapp.web.dto.configuration.FeeConfigurationRequestDTO;
import org.example.insuranceapp.web.dto.configuration.FeeConfigurationResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class FeeConfigurationService implements IFeeConfigurationService {

    private final FeeConfigurationRepository feeRepository;
    private final FeeConfigurationMapper feeMapper;

    @Override
    @Transactional(readOnly = true)
    public Page<FeeConfigurationResponseDTO> listFees(Pageable pageable) {
        return feeRepository.findAll(pageable).map(feeMapper::toDto);
    }

    @Override
    public FeeConfigurationResponseDTO createFee(FeeConfigurationRequestDTO request) {

        FeeConfigurationRequestDTO normalized = normalize(request);

        validateEffectivePeriod(normalized.effectiveFrom(), normalized.effectiveTo());
        validateRiskAdjustmentName(normalized);
        validateNoOverlap(normalized, null);

        FeeConfiguration entity = feeMapper.toEntity(normalized);
        FeeConfiguration saved = feeRepository.save(entity);

        return feeMapper.toDto(saved);
    }

    @Override
    public FeeConfigurationResponseDTO updateFee(Long id, FeeConfigurationRequestDTO request) {

        FeeConfiguration existing = feeRepository.findById(id)
                .orElseThrow(() -> new BusinessException(
                        List.of(new ErrorModel(ErrorCode.FEE_CONFIGURATION_NOT_FOUND))
                ));

        FeeConfigurationRequestDTO normalized = normalize(request);

        validateEffectivePeriod(normalized.effectiveFrom(), normalized.effectiveTo());
        validateRiskAdjustmentName(normalized);
        validateNoOverlap(normalized, id);

        existing.setName(normalized.name());
        existing.setType(normalized.type());
        existing.setPercentage(normalized.percentage());
        existing.setEffectiveFrom(normalized.effectiveFrom());
        existing.setEffectiveTo(normalized.effectiveTo());
        existing.setActive(normalized.active());

        FeeConfiguration saved = feeRepository.save(existing);

        return feeMapper.toDto(saved);
    }


    private void validateRiskAdjustmentName(FeeConfigurationRequestDTO request) {

        if (request.type() != FeeType.RISK_ADJUSTMENT) {
            return;
        }

        String name = request.name();
        if (name == null || name.isBlank()) {
            throw new BusinessException(
                    List.of(new ErrorModel(ErrorCode.INVALID_RISK_ADJUSTMENT_NAME))
            );
        }

        try {
            RiskIndicator.valueOf(name.trim().toUpperCase());
        } catch (IllegalArgumentException ex) {
            throw new BusinessException(
                    List.of(new ErrorModel(ErrorCode.INVALID_RISK_ADJUSTMENT_NAME))
            );
        }
    }

    private void validateNoOverlap(FeeConfigurationRequestDTO request, Long excludeId) {

        // if inactive -> don't care about overlaps
        if (!request.active()) {
            return;
        }

        LocalDate from = request.effectiveFrom();
        LocalDate to = request.effectiveTo() != null
                ? request.effectiveTo()
                : LocalDate.of(9999, 12, 31);

        long overlapping;

        // for global fees (ADMIN_FEE, BROKER_COMMISSION): no overlap per TYPE
        // for risk adjustments: no overlap per (TYPE + NAME), so you can have multiple risks in parallel
        if (request.type() == FeeType.RISK_ADJUSTMENT) {

            String normalizedName = request.name().trim();

            overlapping = feeRepository.countOverlappingActiveByTypeAndName(
                    request.type(),
                    normalizedName,
                    from,
                    to,
                    excludeId
            );

        } else {

            overlapping = feeRepository.countOverlappingActiveByType(
                    request.type(),
                    from,
                    to,
                    excludeId
            );
        }

        if (overlapping > 0) {
            throw new BusinessException(
                    List.of(new ErrorModel(ErrorCode.FEE_OVERLAP_SAME_TYPE))
            );
        }
    }

    private void validateEffectivePeriod(LocalDate from, LocalDate to) {
        if (to != null && to.isBefore(from)) {
            throw new BusinessException(List.of(new ErrorModel(ErrorCode.INVALID_FEE_EFFECTIVE_PERIOD)));
        }
    }

    private FeeConfigurationRequestDTO normalize(FeeConfigurationRequestDTO request) {
        return new FeeConfigurationRequestDTO(
                request.name() == null ? null : request.name().trim(),
                request.type(),
                request.percentage(),
                request.effectiveFrom(),
                request.effectiveTo(),
                request.active()
        );
    }
}
