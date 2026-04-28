package org.example.insuranceapp.domain.currency;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

@Entity
@Table(name = "currency")
@Getter
@Setter
@NoArgsConstructor
public class Currency {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(min = 3, max = 3)
    @Column(nullable = false, unique = true, length = 3)
    private String code;

    @NotBlank
    @Size(max = 64)
    @Column(nullable = false, length = 64)
    private String name;

    @NotNull
    @DecimalMin(value = "0.000001", inclusive = true)
    @Digits(integer = 12, fraction = 6)
    @Column(name = "exchange_rate_to_base", nullable = false, precision = 18, scale = 6)
    private BigDecimal exchangeRateToBase;

    @NotNull
    @Column(name = "is_active", nullable = false)
    private Boolean isActive = true;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    @PrePersist
    void prePersist() {
        OffsetDateTime now = OffsetDateTime.now();
        createdAt = now;
        updatedAt = now;

        if (code != null) code = code.trim().toUpperCase();
        if (name != null) name = name.trim();
        if (isActive == null) isActive = true;
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = OffsetDateTime.now();
        if (code != null) code = code.trim().toUpperCase();
        if (name != null) name = name.trim();
        if (isActive == null) isActive = true;
    }
}
