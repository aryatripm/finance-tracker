package com.financetracker.features.auth.controller;

import com.financetracker.features.auth.model.ForgotPasswordRequest;
import com.financetracker.features.auth.model.LoginRequest;
import com.financetracker.features.auth.model.LoginResponse;
import com.financetracker.features.auth.model.PasswordResetResponse;
import com.financetracker.features.auth.model.RegisterRequest;
import com.financetracker.features.auth.model.RegisterResponse;
import com.financetracker.features.auth.model.ResetPasswordRequest;
import com.financetracker.features.auth.service.AuthService;
import com.financetracker.util.WebResponse;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping(
            path = "/login",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public WebResponse<LoginResponse> login(@RequestBody LoginRequest request) {
        LoginResponse response = authService.login(request);
        return WebResponse.<LoginResponse>builder().data(response).build();
    }

    @PostMapping(
            path = "/register",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public WebResponse<RegisterResponse> register(@RequestBody RegisterRequest request) {
        RegisterResponse response = authService.register(request);
        return WebResponse.<RegisterResponse>builder().data(response).build();
    }

    @PostMapping("/refresh-token")
    public WebResponse<LoginResponse> refreshToken(HttpServletRequest request, HttpServletResponse response) throws IOException {
        LoginResponse res = authService.refreshToken(request, response);
        return WebResponse.<LoginResponse>builder().data(res).build();
    }

    @PostMapping(
            path = "/forgot-password",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public WebResponse<PasswordResetResponse> forgotPassword(@RequestBody ForgotPasswordRequest request) {
        PasswordResetResponse response = authService.forgotPassword(request);
        return WebResponse.<PasswordResetResponse>builder().data(response).build();
    }

    @PostMapping(
            path = "/reset-password",
            consumes = MediaType.APPLICATION_JSON_VALUE,
            produces = MediaType.APPLICATION_JSON_VALUE
    )
    public WebResponse<PasswordResetResponse> resetPassword(@RequestBody ResetPasswordRequest request) {
        PasswordResetResponse response = authService.resetPassword(request);
        return WebResponse.<PasswordResetResponse>builder().data(response).build();
    }

}
