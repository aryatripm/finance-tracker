package com.financetracker.features.role.controller;

import com.financetracker.features.role.model.*;
import com.financetracker.features.role.service.RoleService;
import com.financetracker.features.user.model.UserResponse;
import com.financetracker.util.PagingResponse;
import com.financetracker.util.WebResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/roles")
@RequiredArgsConstructor
public class RoleController {

    private final RoleService roleService;

    @PreAuthorize("hasAuthority('ROLES_CREATE') or hasRole('ADMIN')")
    @PostMapping(
            path = "/",
            produces = MediaType.APPLICATION_JSON_VALUE,
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public WebResponse<RoleResponse> create(@RequestBody CreateRoleRequest request) {
        RoleResponse response = roleService.create(request);
        return WebResponse.<RoleResponse>builder().data(response).build();
    }

    @PreAuthorize("hasAuthority('ROLES_READ') or hasRole('ADMIN')")
    @GetMapping(
            path = "/{id}",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public WebResponse<RoleResponse> get(@PathVariable UUID id) {
        RoleResponse response = roleService.get(id);
        return WebResponse.<RoleResponse>builder().data(response).build();
    }

    @PreAuthorize("hasAuthority('ROLES_READ') or hasRole('ADMIN')")
    @GetMapping(
            path = "/",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public WebResponse<List<RoleResponse>> list(
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "10") Integer size,
            @RequestParam(value = "filter", required = false, defaultValue = "") String filter,
            @RequestParam(value = "sort", required = false, defaultValue = "id") String sort) {
        Page<RoleResponse> responses = roleService.list(page, size, filter, sort);
        return WebResponse.<List<RoleResponse>>builder()
                .data(responses.getContent())
                .paging(PagingResponse.builder()
                        .currentPage(responses.getNumber())
                        .size(responses.getSize())
                        .totalPage(responses.getTotalPages())
                        .totalItem(responses.getTotalElements())
                        .build())
                .build();
    }

    @PreAuthorize("hasAuthority('ROLES_UPDATE') or hasRole('ADMIN')")
    @PutMapping(path = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<RoleResponse> update(@PathVariable UUID id, @RequestBody UpdateRoleRequest request) {
        RoleResponse response = roleService.update(id, request);
        return WebResponse.<RoleResponse>builder().data(response).build();
    }

    @PreAuthorize("hasAuthority('ROLES_DELETE') or hasRole('ADMIN')")
    @DeleteMapping(path = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<String> delete(@PathVariable UUID id) {
        roleService.delete(id);
        return WebResponse.<String>builder().data("OK").build();
    }

    @PreAuthorize("hasAuthority('ROLES_READ') or hasRole('ADMIN')")
    @GetMapping(
            path = "/permissions",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public WebResponse<PermissionResponse> getPermissions() {
        PermissionResponse response = roleService.getPermissions();
        return WebResponse.<PermissionResponse>builder().data(response).build();
    }

    @PreAuthorize("hasAuthority('ROLES_UPDATE') or hasRole('ADMIN')")
    @PutMapping(
            path = "/update-user",
            produces = MediaType.APPLICATION_JSON_VALUE,
            consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public WebResponse<UserResponse> updateUserRole(@RequestBody UpdateUserRoleRequest request) {
        UserResponse response = roleService.updateUserRole(request);
        return WebResponse.<UserResponse>builder().data(response).build();
    }
}
