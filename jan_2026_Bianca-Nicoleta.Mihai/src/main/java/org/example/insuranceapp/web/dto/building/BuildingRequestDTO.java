package org.example.insuranceapp.web.dto.building;


import jakarta.validation.constraints.*;
import org.example.insuranceapp.domain.enums.BuildingType;
import org.example.insuranceapp.domain.enums.RiskIndicator;

import java.math.BigDecimal;
import java.util.Set;

public record BuildingRequestDTO(
        @NotNull Long cityId,

        @NotBlank @Size(max = 200) String street,
        @NotBlank @Size(max = 50) String number,

        @Min(1) @Max(2100) Integer constructionYear,

        @NotNull BuildingType buildingType,

        @Min(0) Integer floors,

        @NotNull
        @DecimalMin(value = "0.00", inclusive = false)
        @Digits(integer = 10, fraction = 2)
        BigDecimal surfaceArea,

        @NotNull
        @DecimalMin(value = "0.00", inclusive = false)
        @Digits(integer = 13, fraction = 2)
        BigDecimal insuredValue,

        Set<RiskIndicator> riskIndicators
) {
}