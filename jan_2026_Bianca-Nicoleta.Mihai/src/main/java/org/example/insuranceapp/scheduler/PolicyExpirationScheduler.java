package org.example.insuranceapp.scheduler;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.insuranceapp.domain.enums.PolicyStatus;
import org.example.insuranceapp.repository.policy.PolicyRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

@Slf4j
@Component
@RequiredArgsConstructor
public class PolicyExpirationScheduler {

    private final PolicyRepository policyRepository;

    // every day at 00:05
    @Scheduled(cron = "0 5 0 * * *")
    public void expirePoliciesDaily() {
        int updated = policyRepository.expirePolicies(
                LocalDate.now(),
                PolicyStatus.ACTIVE,
                PolicyStatus.EXPIRED
        );
        if (updated > 0) {
            log.info("Expired {} policies", updated);
        }
    }
}
