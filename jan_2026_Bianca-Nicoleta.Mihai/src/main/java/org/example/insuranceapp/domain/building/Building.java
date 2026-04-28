package org.example.insuranceapp.domain.building;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.insuranceapp.domain.client.Client;
import org.example.insuranceapp.domain.enums.BuildingType;
import org.example.insuranceapp.domain.enums.RiskIndicator;
import org.example.insuranceapp.domain.geography.City;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "building")
@Getter
@Setter
@NoArgsConstructor
public class Building {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "owner_client_id", nullable = false, foreignKey = @ForeignKey(name = "fk_building_owner"))
    private Client owner;

    @NotNull
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "city_id", nullable = false, foreignKey = @ForeignKey(name = "fk_building_city"))
    private City city;

    @NotBlank
    @Size(max = 200)
    @Column(nullable = false, length = 200)
    private String street;

    @NotBlank
    @Size(max = 50)
    @Column(nullable = false, length = 50)
    private String number;

    @Min(0)
    @Column(name = "construction_year")
    private Integer constructionYear;

    @NotNull
    @Enumerated(EnumType.STRING)
    @Column(name = "building_type", nullable = false, length = 30)
    private BuildingType buildingType;

    @Min(0)
    @Column(nullable = false)
    private Integer floors = 0;

    @NotNull
    @DecimalMin(value = "0.00", inclusive = false)
    @Digits(integer = 10, fraction = 2)
    @Column(name = "surface_area", nullable = false, precision = 12, scale = 2)
    private BigDecimal surfaceArea;

    @NotNull
    @DecimalMin(value = "0.00", inclusive = false)
    @Digits(integer = 13, fraction = 2)
    @Column(name = "insured_value", nullable = false, precision = 15, scale = 2)
    private BigDecimal insuredValue;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "building_risk_indicator",
            joinColumns = @JoinColumn(name = "building_id")
    )
    @Enumerated(EnumType.STRING)
    @Column(name = "risk_indicator", nullable = false, length = 50)
    private Set<RiskIndicator> riskIndicators = new HashSet<>();

}
