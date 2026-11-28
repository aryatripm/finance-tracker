package com.financetracker.features.auth.model;

import com.financetracker.features.user.model.UserResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RegisterResponse {
    private String token;
    private String refreshToken;
    private UserResponse user;
}
