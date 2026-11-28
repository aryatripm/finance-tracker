package com.financetracker.features.auth.service;

import com.financetracker.features.auth.repository.TokenRepository;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.logout.LogoutHandler;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class LogoutService implements LogoutHandler {

    private final TokenRepository tokenRepository;
    private final com.financetracker.features.audit.service.AuditLogService auditLogService;

    @Override
    public void logout(HttpServletRequest request, HttpServletResponse response, Authentication authentication) {
        final String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return;
        }
        final String jwt = authHeader.substring(7);
        var storedToken = tokenRepository.findByToken(jwt)
                .orElse(null);
        if (storedToken != null) {
            storedToken.setExpired(true);
            storedToken.setRevoked(true);
            tokenRepository.save(storedToken);
            // record logout
            try { auditLogService.record("USER", storedToken.getUser().getId().toString(), com.financetracker.features.audit.model.AuditAction.LOGOUT, storedToken.getUser().getUsername(), null, null, com.financetracker.features.audit.model.AuditStatus.SUCCESS, null); } catch (Exception ex) {}
            SecurityContextHolder.clearContext();
        }
    }

}
