package org.example.insuranceapp.service.impl;

import org.example.insuranceapp.web.dto.policy.AppliedAdjustmentDTO;

import java.math.BigDecimal;
import java.util.List;

public record PolicyCalculationResult(
        BigDecimal finalPremium,
        List<AppliedAdjustmentDTO> appliedAdjustments
) {}
