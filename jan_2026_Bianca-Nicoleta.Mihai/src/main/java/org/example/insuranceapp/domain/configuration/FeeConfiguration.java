package org.example.insuranceapp.domain.configuration;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.insuranceapp.domain.enums.FeeType;
import org.example.insuranceapp.domain.util.Auditable;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "fee_configuration")
@Getter
@Setter
@NoArgsConstructor
public class FeeConfiguration extends Auditable {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 128)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private FeeType type;

    @Column(nullable = false, precision = 8, scale = 4)
    private BigDecimal percentage;

    @Column(name = "effective_from", nullable = false)
    private LocalDate effectiveFrom;

    @Column(name = "effective_to")
    private LocalDate effectiveTo;

    @Column(name = "is_active", nullable = false)
    private boolean active = true;

}
