package org.example.insuranceapp.domain.policy;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "policy_applied_adjustment")
@Getter
@Setter
@NoArgsConstructor
public class PolicyAppliedAdjustment {

    @Id
    @Column(name = "policy_id")
    private Long policyId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "policy_id", foreignKey = @ForeignKey(name = "fk_policy_applied_adjustment_policy"))
    private Policy policy;

    @Column(name = "adjustments_json", nullable = false, columnDefinition = "text")
    private String adjustmentsJson;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void prePersist() {
        createdAt = Instant.now();
    }
}
