package com.financetracker.features.module.model;

import com.financetracker.common.Auditable;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.util.List;

@EqualsAndHashCode(callSuper = true, exclude = {"modules"})
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@SQLDelete(sql = "UPDATE module_groups SET is_deleted = true, deleted_date = CURRENT_TIMESTAMP WHERE id = ?")
@SQLRestriction(value = "is_deleted = false")
@EntityListeners(AuditingEntityListener.class)
@Table(name = "module_groups")
public class ModuleGroup extends Auditable<String> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true)
    private String name;

    @Column(name = "icon")
    private String icon;

    @Column(name = "dashboard_url")
    private String dashboardUrl;

    @JsonIgnore
    @OneToMany(mappedBy = "moduleGroup", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Module> modules;
}
