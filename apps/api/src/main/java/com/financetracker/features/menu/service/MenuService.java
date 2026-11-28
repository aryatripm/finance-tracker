package com.financetracker.features.menu.service;

import com.financetracker.features.audit.aspect.Audited;
import com.financetracker.features.audit.model.AuditAction;
import com.financetracker.features.menu.model.CreateMenuRequest;
import com.financetracker.features.menu.model.Menu;
import com.financetracker.features.menu.model.MenuResponse;
import com.financetracker.features.menu.model.SidebarResponse;
import com.financetracker.features.menu.model.UpdateMenuRequest;
import com.financetracker.features.menu.repository.MenuRepository;
import com.financetracker.features.module.model.Module;
import com.financetracker.features.module.model.ModuleGroup;
import com.financetracker.features.module.model.ModuleResponse;
import com.financetracker.features.module.model.Permission;
import com.financetracker.features.module.repository.ModuleRepository;
import com.financetracker.features.user.model.User;
import com.financetracker.features.user.repository.UserRepository;
import com.financetracker.util.QueryHelper;
import com.financetracker.util.ValidationService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.*;
import java.util.stream.Collectors;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@RequiredArgsConstructor
public class MenuService {

    private final ValidationService validationService;
    private final MenuRepository menuRepository;
    private final ModuleRepository moduleRepository;
    private final UserRepository userRepository;
    private final QueryHelper<Menu> queryHelper;

    @Audited(entityName = "MENU", action = AuditAction.CREATE)
    @Transactional
    public MenuResponse create(CreateMenuRequest request) {
        validationService.validate(request);

        var menu = Menu.builder()
                .name(request.getName())
                .menuOrder(999)
                .build();

        if (request.getPath() != null) {
            menu.setPath(request.getPath());
        }
        if (request.getIcon() != null) {
            menu.setIcon(request.getIcon());
        }
        if (request.getParentId() != null) {
            var parentMenu = menuRepository.findById(request.getParentId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parent menu not found"));
            menu.setParent(parentMenu);
        }

        if (request.getModuleId() != null) {
            var module = moduleRepository.findById(request.getModuleId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Module not found"));
            menu.setModule(module);
        }

        menuRepository.save(menu);

        updateOrder(menu, request.getOrder());

        return toMenuResponse(menu, null, true);
    }

    @Transactional(readOnly = true)
    public MenuResponse get(Integer id, Principal user) {
        var menu = menuRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Menu not found"));

        User currentUser = (User) ((UsernamePasswordAuthenticationToken) user).getPrincipal();

        boolean isAdmin = currentUser.getRoles() != null && currentUser.getRoles().stream()
                .anyMatch(r -> "ADMIN".equalsIgnoreCase(r.getName()));

        Set<Integer> accessibleModuleIds = getAccessibleModuleIds(currentUser);
        boolean hasAccess = isAdmin || menu.getModule() == null || accessibleModuleIds.contains(menu.getModule().getId());

        if (!hasAccess) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "You do not have permission to access this menu");
        }

        return toMenuResponse(menu, accessibleModuleIds, isAdmin);
    }

    @Transactional(readOnly = true)
    public Page<MenuResponse> list(int page, int size, String filter, String sort, Principal principal) {
        var user = userRepository.findByUsername(principal.getName()).orElseThrow(
                () -> new ResponseStatusException(NOT_FOUND, "User not found")
        );

        Page<Menu> menus;
        Pageable pageable = PageRequest.of(page, size, queryHelper.buildSort(sort));
        Specification<Menu> spec = queryHelper.buildSpecification(filter, sort);

        boolean isAdmin = user.getRoles() != null && user.getRoles().stream()
                .anyMatch(r -> "ADMIN".equalsIgnoreCase(r.getName()));
        Set<Integer> accessibleModuleIds = getAccessibleModuleIds(user);

        if (!isAdmin) {
            spec = spec.and((root, query, criteriaBuilder) -> {
                if (accessibleModuleIds.isEmpty()) {
                    return criteriaBuilder.isNull(root.get("module"));
                } else {
                    return criteriaBuilder.or(
                            criteriaBuilder.isNull(root.get("module")),
                            root.get("module").get("id").in(accessibleModuleIds)
                    );
                }
            });
        }

        try {
            menus = menuRepository.findAll(spec, pageable);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
        }

        List<MenuResponse> menuResponses = menus.getContent().stream()
                .map(m -> toMenuResponse(m, accessibleModuleIds, isAdmin))
                .toList();

        return new PageImpl<>(menuResponses, pageable, menus.getTotalElements());
    }

    @Transactional(readOnly = true)
    public List<SidebarResponse> listParent(Principal principal) {
        var user = userRepository.findByUsername(principal.getName()).orElseThrow(
                () -> new ResponseStatusException(NOT_FOUND, "User not found")
        );

        String filter = "parent.id eq null";
        String sort = "menuOrder asc";
        Specification<Menu> spec = queryHelper.buildSpecification(filter, sort);

        boolean isAdmin = user.getRoles() != null && user.getRoles().stream()
                .anyMatch(r -> "ADMIN".equalsIgnoreCase(r.getName()));
        Set<Integer> accessibleModuleIds = getAccessibleModuleIds(user);

        if (!isAdmin) {
            spec = spec.and((root, query, criteriaBuilder) -> {
                if (accessibleModuleIds.isEmpty()) {
                    return criteriaBuilder.isNull(root.get("module"));
                } else {
                    return criteriaBuilder.or(
                            criteriaBuilder.isNull(root.get("module")),
                            root.get("module").get("id").in(accessibleModuleIds)
                    );
                }
            });
        }

        List<Menu> menus = menuRepository.findAll(spec);

        Map<Integer, ModuleGroup> groupMap = new LinkedHashMap<>();
        Map<Integer, List<MenuResponse>> groupMenusMap = new LinkedHashMap<>();
        List<MenuResponse> otherMenus = new ArrayList<>();

        for (Menu menu : menus) {
            MenuResponse menuResponse = toMenuResponse(menu, accessibleModuleIds, isAdmin);

            if (menu.getModule() != null && menu.getModule().getModuleGroup() != null) {
                ModuleGroup group = menu.getModule().getModuleGroup();
                groupMap.putIfAbsent(group.getId(), group);
                groupMenusMap.computeIfAbsent(group.getId(), k -> new ArrayList<>()).add(menuResponse);
            } else {
                otherMenus.add(menuResponse);
            }
        }

        List<SidebarResponse> responses = new ArrayList<>();

        for (Map.Entry<Integer, ModuleGroup> entry : groupMap.entrySet()) {
            ModuleGroup group = entry.getValue();
            responses.add(SidebarResponse.builder()
                    .id(group.getId())
                    .name(group.getName())
                    .icon(group.getIcon())
                    .dashboardUrl(group.getDashboardUrl())
                    .menus(groupMenusMap.get(entry.getKey()))
                    .build());
        }

        if (!otherMenus.isEmpty()) {
            responses.add(SidebarResponse.builder()
                    .id(0)
                    .name("Others")
                    .icon("Settings")
                    .dashboardUrl(null)
                    .menus(otherMenus)
                    .build());
        }

        return responses;
    }

    @Audited(entityName = "MENU", action = AuditAction.UPDATE)
    @Transactional
    public MenuResponse update(Integer id, UpdateMenuRequest request) {
        validationService.validate(request);

        var menu = menuRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Menu not found"));

        if (request.getName() != null) {
            menu.setName(request.getName());
        }

        if (request.getPath() != null) {
            menu.setPath(request.getPath());
        }

        if (request.getIcon() != null) {
            menu.setIcon(request.getIcon());
        }

        if (request.getParentId() != null) {
            if (request.getParentId().equals(menu.getId())) {
                throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Menu cannot be its own parent");
            }
            var parentMenu = menuRepository.findById(request.getParentId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parent menu not found"));
            menu.setParent(parentMenu);
        } else {
            menu.setParent(null);
        }

        if (request.getModuleId() != null) {
            var module = moduleRepository.findById(request.getModuleId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Module not found"));
            menu.setModule(module);
        } else {
            menu.setModule(null);
        }

        menuRepository.save(menu);

        if (request.getOrder() != null) {
            updateOrder(menu, request.getOrder());
        }

        return toMenuResponse(menu, null, true);
    }

    private void updateOrder(Menu menu, Integer newOrder) {
        if (newOrder == null || menu.getMenuOrder().equals(newOrder)) {
            return; // No change needed
        }
        Integer oldOrder = menu.getMenuOrder();
        menu.setMenuOrder(newOrder);
        menuRepository.save(menu);

        List<Menu> siblingMenus;
        if (menu.getParent() != null) {
            siblingMenus = menuRepository.findByParentId(menu.getParent().getId())
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parent menu not found"));
        } else {
            siblingMenus = menuRepository.findByParentIsNull()
                    .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Parent menu not found"));
        }

        for (Menu sibling : siblingMenus) {
            if (sibling.getId().equals(menu.getId())) {
                continue; // Skip the updated menu itself
            }
            if (newOrder > oldOrder) {
                // Menu moved down
                if (sibling.getMenuOrder() > oldOrder && sibling.getMenuOrder() <= newOrder) {
                    sibling.setMenuOrder(sibling.getMenuOrder() - 1);
                    menuRepository.save(sibling);
                }
            } else {
                // Menu moved up
                if (sibling.getMenuOrder() < oldOrder && sibling.getMenuOrder() >= newOrder) {
                    sibling.setMenuOrder(sibling.getMenuOrder() + 1);
                    menuRepository.save(sibling);
                }
            }
        }
    }

    @Audited(entityName = "MENU", action = AuditAction.DELETE)
    @Transactional
    public void delete(Integer id) {
        var menu = menuRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Menu not found"));
        updateOrder(menu, Integer.MAX_VALUE);
        menuRepository.delete(menu);
    }

    private Set<Integer> getAccessibleModuleIds(User user) {
        boolean isAdmin = user.getRoles() != null && user.getRoles().stream()
                .anyMatch(r -> "ADMIN".equalsIgnoreCase(r.getName()));
        if (isAdmin) {
            return moduleRepository.findAll().stream()
                    .map(Module::getId)
                    .collect(Collectors.toSet());
        }
        if (user.getRoles() == null) {
            return Collections.emptySet();
        }
        return user.getRoles().stream()
                .filter(r -> r != null && r.getModulePermissions() != null)
                .flatMap(r -> r.getModulePermissions().stream())
                .filter(rmp -> rmp != null && rmp.getModule() != null && rmp.getPermissions() != null
                        && rmp.getPermissions().contains(Permission.READ))
                .map(rmp -> rmp.getModule().getId())
                .collect(Collectors.toSet());
    }

    private MenuResponse toMenuResponse(Menu menu, Set<Integer> accessibleModuleIds, boolean isAdmin) {
        List<MenuResponse> children = new ArrayList<>();
        if (menu.getChildren() != null) {
            children = menu.getChildren().stream()
                    .filter(child -> child != null && (isAdmin || child.getModule() == null
                            || (accessibleModuleIds != null && accessibleModuleIds.contains(child.getModule().getId()))))
                    .sorted(Comparator.comparing(Menu::getMenuOrder, Comparator.nullsLast(Comparator.naturalOrder())))
                    .map(child -> toMenuResponse(child, accessibleModuleIds, isAdmin))
                    .toList();
        }

        ModuleResponse moduleResponse = null;
        if (menu.getModule() != null) {
            moduleResponse = ModuleResponse.builder()
                    .id(menu.getModule().getId())
                    .name(menu.getModule().getName())
                    .moduleGroupId(menu.getModule().getModuleGroup() != null
                            ? menu.getModule().getModuleGroup().getId() : null)
                    .build();
        }

        MenuResponse parentResponse = null;
        if (menu.getParent() != null) {
            Set<Integer> visited = new HashSet<>();
            if (menu.getId() != null) {
                visited.add(menu.getId());
            }
            parentResponse = toParentResponse(menu.getParent(), visited);
        }

        return MenuResponse.builder()
                .id(menu.getId())
                .name(menu.getName())
                .path(menu.getPath())
                .icon(menu.getIcon())
                .order(menu.getMenuOrder())
                .module(moduleResponse)
                .children(children)
                .parent(parentResponse)
                .build();
    }

    private MenuResponse toParentResponse(Menu parent, Set<Integer> visited) {
        if (parent == null || (parent.getId() != null && !visited.add(parent.getId()))) {
            return null;
        }

        ModuleResponse moduleResponse = null;
        if (parent.getModule() != null) {
            moduleResponse = ModuleResponse.builder()
                    .id(parent.getModule().getId())
                    .name(parent.getModule().getName())
                    .moduleGroupId(parent.getModule().getModuleGroup() != null
                            ? parent.getModule().getModuleGroup().getId() : null)
                    .build();
        }

        return MenuResponse.builder()
                .id(parent.getId())
                .name(parent.getName())
                .path(parent.getPath())
                .icon(parent.getIcon())
                .order(parent.getMenuOrder())
                .module(moduleResponse)
                .parent(toParentResponse(parent.getParent(), visited))
                .build();
    }
}
