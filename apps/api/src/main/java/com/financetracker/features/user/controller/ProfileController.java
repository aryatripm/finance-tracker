package com.financetracker.features.user.controller;

import com.financetracker.features.auth.model.ChangePasswordRequest;
import com.financetracker.features.auth.model.ChangePasswordResponse;
import com.financetracker.features.auth.service.AuthService;
import com.financetracker.features.menu.model.SidebarResponse;
import com.financetracker.features.menu.service.MenuService;
import com.financetracker.features.user.model.UserResponse;
import com.financetracker.features.user.service.UserService;
import com.financetracker.util.WebResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/profiles")
@RequiredArgsConstructor
public class ProfileController {

    private final UserService userService;
    private final AuthService authService;
    private final MenuService menuService;

    @PreAuthorize("isAuthenticated()")
    @GetMapping(
            path = "/current",
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public WebResponse<UserResponse> current(Principal user) {
        UserResponse userResponse = userService.get(user.getName());
        return WebResponse.<UserResponse>builder().data(userResponse).build();
    }

    @PreAuthorize("isAuthenticated()")
    @GetMapping(path = "/menus", produces = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<List<SidebarResponse>> listParent(Principal user) {
        List<SidebarResponse> responses = menuService.listParent(user);
        return WebResponse.<List<SidebarResponse>>builder()
                .data(responses)
                .build();
    }

    @PreAuthorize("isAuthenticated()")
    @PatchMapping("/change-password")
    public WebResponse<ChangePasswordResponse> changePassword(@RequestBody ChangePasswordRequest request, Principal user) {
        ChangePasswordResponse response = authService.changePassword(request, user);
        return WebResponse.<ChangePasswordResponse>builder().data(response).build();
    }

}
