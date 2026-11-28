package com.financetracker.features.auth.service;

import com.financetracker.features.auth.model.*;
import com.financetracker.features.auth.repository.TokenRepository;
import com.financetracker.features.role.model.Role;
import com.financetracker.features.role.model.RoleResponse;
import com.financetracker.features.role.repository.RoleRepository;
import com.financetracker.features.user.model.User;
import com.financetracker.features.user.model.UserResponse;
import com.financetracker.features.user.repository.UserRepository;
import com.financetracker.util.JwtService;
import com.financetracker.util.ValidationService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.io.IOException;
import java.security.Principal;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final TokenRepository tokenRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final ValidationService validationService;

    private final com.financetracker.features.audit.service.AuditLogService auditLogService;

    public LoginResponse login(LoginRequest request) {
        validationService.validate(request);

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(),
                            request.getPassword()
                    )
            );
        } catch (BadCredentialsException e) {
            // record failed login attempt
            try { auditLogService.record("USER", null, com.financetracker.features.audit.model.AuditAction.LOGIN_FAILED, request.getUsername(), null, null, com.financetracker.features.audit.model.AuditStatus.FAILURE, "Bad credentials"); } catch (Exception ex) {}
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Username or password wrong");
        } catch (AuthenticationException e) {
            // record failed login
            try { auditLogService.record("USER", null, com.financetracker.features.audit.model.AuditAction.LOGIN_FAILED, request.getUsername(), null, null, com.financetracker.features.audit.model.AuditStatus.FAILURE, e.getMessage()); } catch (Exception ex) {}
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found");
        }

        var user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Username or password wrong"));
        var jwtToken = jwtService.generateToken(user);
        var refreshToken = jwtService.generateRefreshToken(user);
        saveUserToken(user, jwtToken);
        // record successful login
        try { auditLogService.record("USER", user.getId().toString(), com.financetracker.features.audit.model.AuditAction.LOGIN, request.getUsername(), null, null, com.financetracker.features.audit.model.AuditStatus.SUCCESS, null); } catch (Exception ex) {}
        return LoginResponse.builder()
                .token(jwtToken)
                .refreshToken(refreshToken)
                .build();
    }

    public RegisterResponse register(RegisterRequest request) {
        validationService.validate(request);

        if (userRepository.existsByUsername(request.getUsername())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Username already registered");
        }

        Role role = roleRepository.findByName("USER")
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Role not found"));

        var user = User.builder()
                .id(UUID.randomUUID())
                .username(request.getUsername().trim().replaceAll("\\s+", "").toLowerCase())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .roles(new HashSet<>(Set.of(role)))
                .build();
        var savedUser = userRepository.save(user);
        var jwtToken = jwtService.generateToken(user);
        var refreshToken = jwtService.generateRefreshToken(user);
        saveUserToken(user, jwtToken);

        RoleResponse roleResponse = RoleResponse.builder().id(role.getId()).name(role.getName()).build();
        return RegisterResponse.builder()
                .token(jwtToken)
                .refreshToken(refreshToken)
                .user(UserResponse.builder()
                        .id(savedUser.getId().toString())
                        .username(savedUser.getUsername())
                        .email(savedUser.getEmail())
                        .role(roleResponse)
                        .roles(List.of(roleResponse))
                        .build())
                .build();
    }

    public ChangePasswordResponse changePassword(ChangePasswordRequest request, Principal user) {
        validationService.validate(request);

        User currentUser = (User) ((UsernamePasswordAuthenticationToken) user).getPrincipal();

        if (!passwordEncoder.matches(request.getOldPassword(), currentUser.getPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Wrong password");
        }

        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Wrong password");
        }

        currentUser.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(currentUser);
        return ChangePasswordResponse.builder()
                .message("Password changed successfully")
                .build();
    }

    public LoginResponse refreshToken(HttpServletRequest request, HttpServletResponse response) throws IOException {
        final String authHeader = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token is missing");
        }

        final String refreshToken = authHeader.substring(7);
        final String subjectId = jwtService.extractUsername(refreshToken); // It extracts Subject ID now

        if (subjectId == null) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token is invalid");
        }

        // Resolving by ID instead of Username because JWT subject is now User ID
        var user = userRepository.findById(UUID.fromString(subjectId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token is invalid"));

        if (!jwtService.isTokenValid(refreshToken, user)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Token is invalid");
        }

        var accessToken = jwtService.generateToken(user);
        revokeAllUserTokens(user);
        saveUserToken(user, accessToken);
        return LoginResponse.builder()
                .token(accessToken)
                .refreshToken(refreshToken)
                .build();
        //new ObjectMapper().writeValue(response.getOutputStream(), authResponse);
    }

    private void saveUserToken(User user, String jwtToken) {
        var token = Token.builder()
                .user(user)
                .token(jwtToken)
                .expired(false)
                .revoked(false)
                .build();
        tokenRepository.save(token);
    }

    private void revokeAllUserTokens(User user) {
        var validUserTokens = tokenRepository.findAllValidTokenByUser(user.getUsername());
        if (validUserTokens.isEmpty())
            return;
        validUserTokens.forEach(token -> {
            token.setExpired(true);
            token.setRevoked(true);
        });
        tokenRepository.saveAll(validUserTokens);
    }

}
