package org.example.insuranceapp.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final CustomUserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String auth = request.getHeader("Authorization");

        System.out.println("REQUEST URI: " + request.getRequestURI());
        System.out.println("AUTH HEADER EXISTS: " + (auth != null));

        if (auth == null || !auth.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = auth.substring(7);

        try {
            String email = jwtService.parse(token).getBody().getSubject();

            System.out.println("JWT EMAIL: " + email);

            if (email != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails ud = userDetailsService.loadUserByUsername(email);

                System.out.println("USER AUTHORITIES: " + ud.getAuthorities());

                var authentication = new UsernamePasswordAuthenticationToken(
                        ud,
                        null,
                        ud.getAuthorities()
                );

                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                SecurityContextHolder.getContext().setAuthentication(authentication);

                System.out.println("AUTH SET: " + SecurityContextHolder.getContext().getAuthentication());
            }
        } catch (Exception ex) {
            System.out.println("JWT FILTER ERROR: " + ex.getClass().getName());
            System.out.println("JWT FILTER MESSAGE: " + ex.getMessage());
        }

        filterChain.doFilter(request, response);
    }
}