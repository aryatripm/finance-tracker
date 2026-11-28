package com.financetracker.util;

import com.financetracker.features.auth.repository.TokenRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Slf4j
@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;
    private final TokenRepository tokenRepository;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {

        String path = request.getServletPath();
        log.debug("Filtering request: {} {}", request.getMethod(), path);

        // Skip the filter for authentication endpoints
        if (path.contains("/api/v1/auth")) {
            log.trace("Skipping JWT filter for auth path: {}", path);
            filterChain.doFilter(request, response);
            return;
        }

        // Check for the Authorization header
        final String authHeader = request.getHeader("Authorization");
        if (authHeader == null || authHeader.isBlank() || !authHeader.startsWith("Bearer ") || authHeader.length() <= 11) {
            log.trace("No Authorization header or not a Bearer token for request {} {}", request.getMethod(), path);
            filterChain.doFilter(request, response);
            return;
        }

        // Extract JWT from the Authorization header
        String username;
        String jwt;
        try {
            jwt = authHeader.substring(7);
            username = jwtService.extractUsername(jwt);
        } catch (Exception e) {
            // If there's an error extracting the JWT, continue with the filter chain
            log.warn("Failed to extract username from JWT: {}", e.getMessage());
            filterChain.doFilter(request, response);
            return;
        }

        try {
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);
                var isTokenValid = tokenRepository.findByToken(jwt)
                        .map(t -> !t.isExpired() && !t.isRevoked())
                        .orElse(false);
                if (jwtService.isTokenValid(jwt, userDetails) && isTokenValid) {
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                    log.debug("JWT authenticated user: {} for request {} {}", username, request.getMethod(), path);
                } else {
                    log.debug("Invalid or revoked token for user: {}", username);
                }
            }
        } catch (Exception ex) {
            log.error("Error during JWT validation: {}", ex.getMessage(), ex);
        }
        filterChain.doFilter(request, response);
    }
}
