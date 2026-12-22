package com.financetracker.util;

import com.financetracker.features.apikey.model.ApiKey;
import com.financetracker.features.apikey.service.ApiKeyService;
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
import java.util.Optional;

@Slf4j
@Component
@RequiredArgsConstructor
public class ApiKeyAuthenticationFilter extends OncePerRequestFilter {

    private final ApiKeyService apiKeyService;
    private final UserDetailsService userDetailsService;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        String servletPath = request.getServletPath();
        final String path = (servletPath == null || servletPath.isEmpty())
                ? request.getRequestURI()
                : servletPath;
        // Skip auth endpoints
        if (path.contains("/api/v1/auth")) {
            filterChain.doFilter(request, response);
            return;
        }

        final String apiKeyHeader = request.getHeader("X-API-KEY");
        if (apiKeyHeader == null || apiKeyHeader.isBlank()) {
            filterChain.doFilter(request, response);
            return;
        }

        // Limit endpoint access for API keys
        if (!path.startsWith("/api/v1/webhook")) {
            log.warn("API key attempted to access restricted endpoint: {}. Only webhook endpoints are allowed.", path);
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "API Key is only allowed for webhook endpoints");
            return;
        }

        Optional<ApiKey> apiKeyOpt = apiKeyService.findByKey(apiKeyHeader);
        if (apiKeyOpt.isEmpty()) {
            // Karena endpoint tertentu (seperti email-forward) bisa mengirimkan data API key secara lowercase
            apiKeyOpt = apiKeyService.findByKeyIgnoreCase(apiKeyHeader);
        }

        apiKeyOpt.ifPresent(apiKey -> {
            if (!apiKey.isRevoked()) {
                try {
                    UserDetails userDetails = userDetailsService.loadUserByUsername(apiKey.getUser().getUsername());
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                    log.debug("API key authenticated user: {} for request {}", userDetails.getUsername(), path);
                } catch (Exception e) {
                    log.warn("Failed to authenticate using API key: {} - {}", apiKey.getId(), e.getMessage());
                }
            }
        });

        filterChain.doFilter(request, response);
    }
}
