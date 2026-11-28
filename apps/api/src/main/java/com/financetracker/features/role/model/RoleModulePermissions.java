package com.financetracker.features.role.model;

import com.financetracker.features.module.model.Module;
import com.financetracker.features.module.model.Permission;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.util.Set;
import java.util.UUID;

@Getter
@Setter
@ToString(exclude = {"role", "module"})
@EqualsAndHashCode(exclude = {"role", "module"})
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "role_module_permissions")
public class RoleModulePermissions {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @JsonIgnore
    @ManyToOne
    @JoinColumn(name = "role_id")
    private Role role;

    @ManyToOne
    @JoinColumn(name = "module_id")
    private Module module;

    @Enumerated(EnumType.STRING)
    @Column(name = "permissions")
    private Set<Permission> permissions;
}