package com.financetracker.features.user.controller;

import com.financetracker.features.auth.service.AuthService;
import com.financetracker.features.user.model.UserResponse;
import com.financetracker.features.user.service.UserService;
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
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final AuthService authService;

    @PreAuthorize("hasAuthority('USERS_READ') or hasRole('ADMIN')")
    @GetMapping(
            path = "/",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public WebResponse<List<UserResponse>> findAll(
            @RequestParam(value = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(value = "size", required = false, defaultValue = "10") Integer size,
            @RequestParam(value = "filter", required = false, defaultValue = "") String filter,
            @RequestParam(value = "sort", required = false, defaultValue = "id") String sort) {
        Page<UserResponse> responses = userService.list(page, size, filter, sort);
        return WebResponse.<List<UserResponse>>builder()
                .data(responses.getContent())
                .paging(PagingResponse.builder()
                        .currentPage(responses.getNumber())
                        .size(responses.getSize())
                        .totalPage(responses.getTotalPages())
                        .totalItem(responses.getTotalElements())
                        .build())
                .build();
    }

    @PreAuthorize("hasAuthority('USERS_READ') or hasRole('ADMIN')")
    @GetMapping(
            path = "/{username}",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public WebResponse<UserResponse> findByUsername(@PathVariable String username) {
        UserResponse responses = userService.get(username);
        return WebResponse.<UserResponse>builder().data(responses).build();
    }

    @PreAuthorize("hasAuthority('USERS_DELETE') or hasRole('ADMIN')")
    @DeleteMapping(path = "/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<String> delete(@PathVariable UUID id) {
        userService.delete(id);
        return WebResponse.<String>builder().data("OK").build();
    }
}
