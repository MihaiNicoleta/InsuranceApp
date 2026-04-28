package org.example.insuranceapp.repository.policy;

import org.example.insuranceapp.domain.policy.PolicyAppliedAdjustment;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PolicyAppliedAdjustmentRepository extends JpaRepository<PolicyAppliedAdjustment, Long> {
}
