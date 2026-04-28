package org.example.insuranceapp.scheduler;

import org.example.insuranceapp.domain.enums.PolicyStatus;
import org.example.insuranceapp.repository.policy.PolicyRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PolicyExpirationSchedulerTest {

    @Mock
    PolicyRepository policyRepository;

    @InjectMocks
    PolicyExpirationScheduler scheduler;

    @Test
    void callsExpirePoliciesWithTodayActiveToExpired() {
        when(policyRepository.expirePolicies(any(LocalDate.class), eq(PolicyStatus.ACTIVE), eq(PolicyStatus.EXPIRED)))
                .thenReturn(2);

        scheduler.expirePoliciesDaily();

        verify(policyRepository).expirePolicies(any(LocalDate.class), eq(PolicyStatus.ACTIVE), eq(PolicyStatus.EXPIRED));
        verifyNoMoreInteractions(policyRepository);
    }
}
