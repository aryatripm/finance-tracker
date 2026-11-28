package com.financetracker.features.role.model;

import com.financetracker.common.Auditable;
import com.financetracker.features.user.model.User;
import com.financetracker.util.UUIDConverter;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;


@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@SQLDelete(sql = "UPDATE roles SET is_deleted = true, deleted_date = CURRENT_TIMESTAMP WHERE id = ?")
@SQLRestriction(value = "is_deleted = false")
@EntityListeners(AuditingEntityListener.class)
@Table(name = "roles")
public class Role extends Auditable<String> {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Convert(converter = UUIDConverter.class)
    private UUID id;

    @NonNull
    @Column(nullable = false, unique = true)
    private String name;

    @JsonIgnore
    @OneToMany(mappedBy = "role", fetch = FetchType.EAGER, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RoleModulePermissions> modulePermissions;

    @JsonIgnore
    @ManyToMany(mappedBy = "roles")
    private List<User> users;

    public List<SimpleGrantedAuthority> getAuthorities() {
        List<SimpleGrantedAuthority> authorities = new ArrayList<>();
        if (name != null && !name.isBlank()) {
            authorities.add(new SimpleGrantedAuthority("ROLE_" + name.toUpperCase()));
        }
        if (modulePermissions != null) {
            authorities.addAll(modulePermissions
                    .stream()
                    .filter(p -> p != null && p.getModule() != null && p.getPermissions() != null)
                    .flatMap(permission -> permission.getPermissions().stream()
                            .map(perm -> new SimpleGrantedAuthority(permission.getModule().getName() + "_" + perm.name())))
                    .toList());
        }
        return authorities;
    }

}
