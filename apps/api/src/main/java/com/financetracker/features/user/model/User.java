package com.financetracker.features.user.model;

import com.financetracker.common.Auditable;
import com.financetracker.features.auth.model.Token;
import com.financetracker.features.role.model.Role;
import com.financetracker.features.transaction.model.TransactionCategory;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.*;
import java.util.stream.Collectors;

@EqualsAndHashCode(callSuper = true)
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@SQLDelete(sql = "UPDATE users SET is_deleted = true, deleted_date = CURRENT_TIMESTAMP WHERE id = ?")
@SQLRestriction(value = "is_deleted = false")
@EntityListeners(AuditingEntityListener.class)
@Table(name = "users")
public class User extends Auditable<String> implements UserDetails {

    @Id
    private UUID id;
    private String username;
    @JsonIgnore
    private String password;
    private String email;

    @Builder.Default
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
            name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id")
    )
    private Set<Role> roles = new HashSet<>();

    @JsonIgnore
    @OneToMany(mappedBy = "user")
    private List<Token> tokens;

    @JsonIgnore
    @OneToMany(mappedBy = "user")
    private List<TransactionCategory> transactionCategories;

    @Override
    @JsonIgnore
    public Collection<? extends GrantedAuthority> getAuthorities() {
        if (roles == null || roles.isEmpty()) return List.of();
        return roles.stream()
                .filter(Objects::nonNull)
                .flatMap(role -> role.getAuthorities().stream())
                .collect(Collectors.toSet());
    }

    @Deprecated
    public Role getRole() {
        if (roles == null || roles.isEmpty()) return null;
        return roles.iterator().next();
    }

    @Deprecated
    public void setRole(Role role) {
        if (this.roles == null) {
            this.roles = new HashSet<>();
        }
        this.roles.clear();
        if (role != null) {
            this.roles.add(role);
        }
    }

}
