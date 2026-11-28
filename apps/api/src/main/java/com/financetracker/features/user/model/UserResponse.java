package com.financetracker.features.user.model;

import com.financetracker.features.role.model.RoleResponse;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UserResponse {
    private String id;
    private String username;
    private String email;
    private RoleResponse role;
    private List<RoleResponse> roles;
}
