package org.example.insuranceapp.web.controller;

import lombok.RequiredArgsConstructor;
import org.example.insuranceapp.domain.UserAccount;
import org.example.insuranceapp.domain.enums.UserRole;
import org.example.insuranceapp.repository.user.UserAccountRepository;
import org.example.insuranceapp.security.JwtService;
import org.example.insuranceapp.web.dto.auth.LoginResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final UserAccountRepository userAccountRepository;
    private final PasswordEncoder passwordEncoder;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody AuthRequest request) {
        System.out.println("Email: " + request.email());
        System.out.println("Password (raw): " + request.password());

        var userOpt = userAccountRepository.findByEmailIgnoreCase(request.email());

        if (userOpt.isPresent()) {
            var u = userOpt.get();
            System.out.println("HASH DIN DB: " + u.getPasswordHash());
            System.out.println("MATCH? " + passwordEncoder.matches(request.password(), u.getPasswordHash()));
        } else {
            System.out.println("USER NU EXISTA");
        }

        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.email(), request.password())
        );

        String token = jwtService.generate(auth);
        String role = auth.getAuthorities()
                .stream()
                .findFirst()
                .map(GrantedAuthority::getAuthority)
                .orElse("ROLE_USER");
        String firstName;
        String lastName;
        UserAccount user = userAccountRepository.findByEmailIgnoreCase(auth.getName()).orElseThrow();

        if (user.getRole() == UserRole.BROKER) {
            String fullName = user.getBroker().getName(); // ex: "Ion Popescu"
            String[] parts = fullName.split(" ", 2);

            firstName = parts[0];
            lastName = parts.length > 1 ? parts[1] : "";
        } else {
            String fullName = user.getAdministrator().getName();
            String[] parts = fullName.split(" ", 2);

            firstName = parts[0];
            lastName = parts.length > 1 ? parts[1] : "";
        }


        return ResponseEntity.ok(new LoginResponse(
                token,
                auth.getName(),
                role,
                firstName,
                lastName
        ));
    }

    public static record AuthRequest(String email, String password) {
    }
}