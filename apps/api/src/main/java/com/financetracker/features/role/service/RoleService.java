package com.financetracker.features.role.service;

import com.financetracker.features.module.model.Module;
import com.financetracker.features.module.model.Permission;
import com.financetracker.features.module.repository.ModuleRepository;
import com.financetracker.features.role.model.*;
import com.financetracker.features.role.repository.RoleRepository;
import com.financetracker.features.user.model.UserResponse;
import com.financetracker.features.user.repository.UserRepository;
import com.financetracker.util.QueryHelper;
import com.financetracker.util.ValidationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.financetracker.features.audit.aspect.Audited;
import com.financetracker.features.audit.model.AuditAction;
import org.springframework.web.server.ResponseStatusException;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class RoleService {

    private final ValidationService validationService;
    private final RoleRepository roleRepository;
    private final UserRepository userRepository;
    private final ModuleRepository moduleRepository;
    private final QueryHelper<Role> queryHelper;

    @Audited(entityName = "ROLE", action = AuditAction.CREATE)
    public RoleResponse create(CreateRoleRequest request) {
        validationService.validate(request);

        if (!request.getModules().isEmpty()) {
            for (var module : request.getModules()) {
                if (module.getModuleId() == null || !moduleRepository.existsById(module.getModuleId())) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Module name is not found");
                }

                for (String permission : module.getPermissions()) {
                    try {
                        Permission.valueOf(permission);
                    } catch (IllegalArgumentException e) {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid permission: " + permission);
                    }
                }
            }
        }

        var role = Role.builder()
                .name(request.getName())
                .build();

        List<RoleModulePermissions> modulePermissionsList = new ArrayList<>();

        for (var reqModule : request.getModules()) {

            Module module = moduleRepository.findById(reqModule.getModuleId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Module not found: " + reqModule.getModuleId()));

            Set<Permission> permissions = new HashSet<>();

            for (String permStr : reqModule.getPermissions()) {
                try {
                    permissions.add(Permission.valueOf(permStr));
                } catch (IllegalArgumentException e) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid permission: " + permStr);
                }
            }

            RoleModulePermissions rmp = RoleModulePermissions.builder()
                    .role(role)
                    .module(module)
                    .permissions(permissions)
                    .build();
            modulePermissionsList.add(rmp);
        }

        role.setModulePermissions(modulePermissionsList);
        roleRepository.save(role);

        return toRoleResponse(role);
    }

    public RoleResponse get(UUID id) {
        var role = roleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Role not found"));
        return toRoleResponse(role);
    }

    public Role getByName(String name) {
        return roleRepository.findByName(name)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Role not found"));
    }

    public Page<RoleResponse> list(int page, int size, String filter, String sort) {
        Page<Role> roles;
        Pageable pageable = PageRequest.of(page, size, queryHelper.buildSort(sort));
        Specification<Role> spec = queryHelper.buildSpecification(filter, sort);
        try {
            roles = roleRepository.findAll(spec, pageable);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }

        List<RoleResponse> roleResponses = roles.getContent().stream()
                .map(this::toRoleResponse)
                .toList();
        return new PageImpl<>(roleResponses, pageable, roles.getTotalElements());
    }

    @Audited(entityName = "ROLE", action = AuditAction.UPDATE)
    @Transactional
    public RoleResponse update(UUID id, UpdateRoleRequest request) {
        validationService.validate(request);

        var role = roleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Role not found"));

        if (request.getName() != null) {
            role.setName(request.getName());
        }

        if (request.getModules() != null) {

            List<RoleModulePermissions> modulePermissionsSet = role.getModulePermissions();

            if (modulePermissionsSet == null) {
                modulePermissionsSet = new ArrayList<>();
            } else {
                modulePermissionsSet.clear();
            }

            for (CreateRoleRequest.ModulePermissionsDto moduleDto : request.getModules()) {

                Module module = moduleRepository.findById(moduleDto.getModuleId())
                        .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Module not found: " + moduleDto.getModuleId()));

                Set<Permission> permissions = new HashSet<>();

                for (String permStr : moduleDto.getPermissions()) {
                    try {
                        permissions.add(Permission.valueOf(permStr));
                    } catch (IllegalArgumentException e) {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Invalid permission: " + permStr);
                    }
                }

                RoleModulePermissions rmp = RoleModulePermissions.builder()
                        .role(role)
                        .module(module)
                        .permissions(permissions)
                        .build();
                modulePermissionsSet.add(rmp);
            }

            role.setModulePermissions(modulePermissionsSet);
        }

        roleRepository.save(role);

        return toRoleResponse(role);
    }

    public UserResponse updateUserRole(UpdateUserRoleRequest request) {
        validationService.validate(request);

        var user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));

        List<UUID> roleIds = request.getRoleIds();
        if ((roleIds == null || roleIds.isEmpty()) && request.getRoleId() != null) {
            roleIds = List.of(request.getRoleId());
        }

        if (roleIds == null || roleIds.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Role IDs cannot be empty");
        }

        List<Role> roles = roleRepository.findAllById(roleIds);
        if (roles.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Roles not found");
        }

        user.setRoles(new HashSet<>(roles));
        userRepository.save(user);

        List<RoleResponse> roleResponses = roles.stream()
                .map(r -> RoleResponse.builder().id(r.getId()).name(r.getName()).build())
                .toList();

        return UserResponse.builder()
                .id(user.getId().toString())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(roleResponses.isEmpty() ? null : roleResponses.get(0))
                .roles(roleResponses)
                .build();
    }

    public PermissionResponse getPermissions() {
        List<String> permissions = Arrays.stream(Permission.values())
                .map(Enum::name)
                .collect(Collectors.toList());

        return PermissionResponse.builder()
                .permissions(permissions)
                .build();
    }

    @Audited(entityName = "ROLE", action = AuditAction.DELETE)
    public void delete(UUID id) {
        var role = roleRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Role not found"));

        if (role.getName().equalsIgnoreCase("Admin") || role.getName().equalsIgnoreCase("User")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot delete Admin or User role");
        }

        if (role.getUsers() != null) {
            role.getUsers().forEach((user) -> {
                if (!user.isDeleted()) {
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot delete role assigned to users");
                }
            });
        }
        roleRepository.delete(role);
    }

    private RoleResponse toRoleResponse(Role role) {
        return RoleResponse.builder()
                .id(role.getId())
                .name(role.getName())
                .modules(role.getModulePermissions() != null ? role.getModulePermissions().stream().map(rmp -> RoleModuleResponse.builder()
                        .id(rmp.getModule().getId())
                        .name(rmp.getModule().getName())
                        .permissions(rmp.getPermissions().stream().map(Enum::name).collect(Collectors.toSet()))
                        .build()).toList() : null)
                .build();
    }
}
