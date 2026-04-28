package org.example.insuranceapp.domain.configuration;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.insuranceapp.domain.enums.BuildingType;
import org.example.insuranceapp.domain.enums.RiskLevel;
import org.example.insuranceapp.domain.util.Auditable;

import java.math.BigDecimal;


@Entity
@Table(name = "risk_factor_configuration")
@Getter
@Setter
@NoArgsConstructor
public class RiskFactorConfiguration extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private RiskLevel level;

    // for level = COUNTRY / COUNTY / CITY
    @Column(name = "reference_id")
    private Long referenceId;

    // for level = BUILDING_TYPE
    @Enumerated(EnumType.STRING)
    @Column(name = "building_type", length = 32)
    private BuildingType buildingType;

    @Column(name = "adjustment_percentage", nullable = false, precision = 8, scale = 4)
    private BigDecimal adjustmentPercentage;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;


}
