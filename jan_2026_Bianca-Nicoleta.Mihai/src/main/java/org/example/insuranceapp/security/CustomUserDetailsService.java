package org.example.insuranceapp.security;

import lombok.RequiredArgsConstructor;
import org.example.insuranceapp.domain.UserAccount;
import org.example.insuranceapp.domain.enums.BrokerStatus;
import org.example.insuranceapp.domain.enums.UserRole;
import org.example.insuranceapp.repository.user.UserAccountRepository;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserAccountRepository repo;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserAccount u = repo.findByEmailIgnoreCase(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        if (!u.isEnabled()) {
            throw new DisabledException("User disabled");
        }

        if (u.getRole() == UserRole.BROKER) {
            if (u.getBroker() == null || u.getBroker().getStatus() != BrokerStatus.ACTIVE) {
                throw new DisabledException("Broker inactive");
            }
        }

        return User.withUsername(u.getEmail())
                .password(u.getPasswordHash())
                .roles(u.getRole().name())
                .build();
    }
}