package com.financetracker.features.user.service;

import com.financetracker.features.auth.model.RegisterRequest;
import com.financetracker.features.role.model.Role;
import com.financetracker.features.role.model.RoleModuleResponse;
import com.financetracker.features.role.model.RoleResponse;
import com.financetracker.features.role.repository.RoleRepository;
import com.financetracker.features.user.model.User;
import com.financetracker.features.user.model.UserResponse;
import com.financetracker.features.user.repository.UserRepository;
import com.financetracker.util.QueryHelper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import com.financetracker.features.audit.aspect.Audited;
import com.financetracker.features.audit.model.AuditAction;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final QueryHelper<User> queryHelper;

    public UserResponse get(String username) {
        var user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "User not found"));
        return toUserResponse(user);
    }

    public Page<UserResponse> list(int page, int size, String filter, String sort) {
        Page<User> users;
        Pageable pageable = PageRequest.of(page, size, queryHelper.buildSort(sort));
        Specification<User> spec = queryHelper.buildSpecification(filter, sort);
        try {
            users = userRepository.findAll(spec, pageable);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }

        List<UserResponse> usersResponses = users.getContent().stream()
                .map(this::toUserResponse)
                .toList();
        return new PageImpl<>(usersResponses, pageable, users.getTotalElements());
    }

    @Audited(entityName = "USER", action = AuditAction.CREATE)
    public void register(RegisterRequest request) {
        String normalizedUsername = request.getUsername().trim().replaceAll("\\s+", "").toLowerCase();
        if (userRepository.existsByUsernameIgnoreCase(normalizedUsername)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Username already registered");
        }
        String normalizedEmail = request.getEmail() != null && !request.getEmail().isBlank()
                ? request.getEmail().trim().toLowerCase()
                : null;
        if (normalizedEmail != null && userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email already registered");
        }
        Role adminRole = roleRepository.findByName("ADMIN").orElseThrow();
        var user = User.builder()
                .id(UUID.randomUUID())
                .username(normalizedUsername)
                .email(normalizedEmail)
                .password(passwordEncoder.encode(request.getPassword()))
                .roles(new HashSet<>(Set.of(adminRole)))
                .build();
        userRepository.save(user);
    }

    @Audited(entityName = "USER", action = AuditAction.DELETE)
    public void delete(UUID id) {
        var user = userRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        userRepository.delete(user);
    }

    private UserResponse toUserResponse(User user) {
        List<RoleResponse> roleResponses = user.getRoles() == null ? List.of() : user.getRoles().stream()
                .filter(Objects::nonNull)
                .map(role -> RoleResponse.builder()
                        .id(role.getId())
                        .name(role.getName())
                        .modules(role.getModulePermissions() == null ? List.of() : role.getModulePermissions().stream()
                                .filter(Objects::nonNull)
                                .map(rmp -> RoleModuleResponse.builder()
                                        .id(rmp.getModule().getId())
                                        .name(rmp.getModule().getName())
                                        .permissions(rmp.getPermissions().stream().map(Enum::name).collect(Collectors.toSet()))
                                        .build()).toList())
                        .build())
                .toList();

        return UserResponse.builder()
                .id(user.getId().toString())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(roleResponses.isEmpty() ? null : roleResponses.get(0))
                .roles(roleResponses)
                .build();
    }

}
