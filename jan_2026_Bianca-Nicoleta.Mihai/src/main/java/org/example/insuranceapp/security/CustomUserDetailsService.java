package org.example.insuranceapp.security;

import lombok.RequiredArgsConstructor;
import org.example.insuranceapp.domain.UserAccount;
import org.example.insuranceapp.domain.enums.BrokerStatus;
import org.example.insuranceapp.domain.enums.UserRole;
import org.example.insuranceapp.repository.user.UserAccountRepository;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserAccountRepository repo;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserAccount u = repo.findByEmailIgnoreCase(username)
                .orElseThrow(() -> new UsernameNotFoundException("User not found"));
        System.out.println("DB USER EMAIL: " + u.getEmail());
        System.out.println("DB USER ROLE: " + u.getRole());
        System.out.println("DB USER ENABLED: " + u.isEnabled());
        System.out.println("DB USER BROKER: " + u.getBroker());

        if (u.getBroker() != null) {
            System.out.println("DB BROKER STATUS: " + u.getBroker().getStatus());
        }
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