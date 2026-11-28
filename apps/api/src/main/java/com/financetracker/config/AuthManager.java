package com.financetracker.config;

import com.financetracker.features.module.model.Permission;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.security.authorization.AuthorizationDecision;
import org.springframework.security.authorization.AuthorizationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.web.access.intercept.RequestAuthorizationContext;
import org.springframework.stereotype.Component;

import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/**
 * @deprecated Replaced by standard Spring Security method-level authorization ({@code @PreAuthorize})
 *             and role/module permissions evaluated via {@code @EnableMethodSecurity}.
 */
@Deprecated
@Component
public class AuthManager implements AuthorizationManager<RequestAuthorizationContext> {

    @Override
    public AuthorizationDecision check(Supplier<Authentication> authentication, RequestAuthorizationContext context) {
        Authentication auth = authentication.get();
        if (auth == null || !auth.isAuthenticated()) {
            return new AuthorizationDecision(false);
        }

        // Extract authorities efficiently
        Set<String> authorities = auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toSet());

        if (authorities.contains("ROLE_ANONYMOUS")) {
            return new AuthorizationDecision(false);
        }

        HttpServletRequest request = context.getRequest();
        String path = request.getRequestURI(); 
        String method = request.getMethod(); 

        // Map HTTP methods directly to required permissions
        Permission requiredPermission = switch (method.toUpperCase()) {
            case "GET" -> Permission.READ;
            case "POST" -> Permission.CREATE;
            case "PUT", "PATCH" -> Permission.UPDATE;
            case "DELETE" -> Permission.DELETE;
            default -> null; // Unsupported method
        };

        if (requiredPermission == null) {
            return new AuthorizationDecision(false);
        }

        // Split URL path into segments for exact matching (secure against substring spoofing)
        String[] pathSegments = path.toLowerCase().split("/");

        // Check if the user has the required permission mapped to a matching module in the path
        boolean hasPermission = authorities.stream().anyMatch(authority -> {
            // Find the last index of '_' to properly parse modules with underscores (e.g., 'master_data')
            int lastUnderscore = authority.lastIndexOf("_");
            if (lastUnderscore == -1) return false;

            String moduleName = authority.substring(0, lastUnderscore).toLowerCase();
            String perm = authority.substring(lastUnderscore + 1).toUpperCase();

            // 1. Matched with expected Required Permission
            if (!perm.equals(requiredPermission.name())) {
                return false;
            }

            // 2. Secure Module Match: At least one path segment must exactly match the module name
            for (String segment : pathSegments) {
                if (segment.equals(moduleName)) {
                    return true;
                }
            }
            return false;
        });

        return new AuthorizationDecision(hasPermission);
    }
}
