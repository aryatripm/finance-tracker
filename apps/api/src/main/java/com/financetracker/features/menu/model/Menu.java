package com.financetracker.features.menu.model;

import com.financetracker.common.Auditable;
import com.financetracker.features.module.model.Module;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.SQLDelete;
import org.hibernate.annotations.SQLRestriction;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.util.ArrayList;
import java.util.List;

@EqualsAndHashCode(callSuper = true, exclude = {"module", "parent", "children"})
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@SQLDelete(sql = "UPDATE menus SET is_deleted = true, deleted_date = CURRENT_TIMESTAMP WHERE id = ?")
@SQLRestriction(value = "is_deleted = false")
@EntityListeners(AuditingEntityListener.class)
@Table(name = "menus")
public class Menu extends Auditable<String> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String name;

    @Column(name = "path")
    private String path;

    @Column(name = "icon")
    private String icon;

    @Column(nullable = false)
    private Integer menuOrder;

    @ManyToOne
    private Menu parent;

    @OneToMany(mappedBy = "parent")
    private List<Menu> children;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "module_id")
    private Module module;
}
