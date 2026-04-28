package org.example.insuranceapp.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.example.insuranceapp.domain.enums.BrokerStatus;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "broker")
@Getter
@Setter
@NoArgsConstructor
public class Broker {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "broker_code", nullable = false, unique = true, length = 32)
    private String brokerCode;

    @Column(nullable = false, length = 128)
    private String name;

    @Column(nullable = false, length = 200, unique = true)
    private String email;

    @Column(nullable = false, length = 50, unique = true)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 16)
    private BrokerStatus status = BrokerStatus.ACTIVE;

    @Column(name = "commission_percentage", precision = 5, scale = 2)
    private BigDecimal commissionPercentage;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @OneToOne(mappedBy = "broker", fetch = FetchType.LAZY)
    private UserAccount userAccount;

    @PrePersist
    void prePersist() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
        if (brokerCode != null) brokerCode = brokerCode.trim().toUpperCase();
        if (name != null) name = name.trim();
        if (email != null) email = email.trim();
        if (phone != null) phone = phone.trim();
    }

    @PreUpdate
    void preUpdate() {
        updatedAt = Instant.now();
        if (brokerCode != null) brokerCode = brokerCode.trim().toUpperCase();
        if (name != null) name = name.trim();
        if (email != null) email = email.trim();
        if (phone != null) phone = phone.trim();
    }
}
