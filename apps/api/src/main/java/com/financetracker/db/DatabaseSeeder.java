package com.financetracker.db;

import com.financetracker.features.asset.model.Asset;
import com.financetracker.features.asset.model.AssetType;
import com.financetracker.features.asset.repository.AssetRepository;
import com.financetracker.features.menu.model.Menu;
import com.financetracker.features.menu.repository.MenuRepository;
import com.financetracker.features.module.model.Module;
import com.financetracker.features.module.model.ModuleGroup;
import com.financetracker.features.module.repository.ModuleGroupRepository;
import com.financetracker.features.module.repository.ModuleRepository;
import com.financetracker.features.role.model.Role;
import com.financetracker.features.role.model.RoleModulePermissions;
import com.financetracker.features.role.repository.RoleRepository;
import com.financetracker.features.transaction.model.Transaction;
import com.financetracker.features.transaction.model.TransactionCategory;
import com.financetracker.features.transaction.model.TransactionType;
import com.financetracker.features.transaction.repository.TransactionCategoryRepository;
import com.financetracker.features.transaction.repository.TransactionRepository;
import com.financetracker.features.user.model.User;
import com.financetracker.features.user.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Profile;
import org.springframework.context.event.ContextRefreshedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;
import java.util.logging.Logger;

import static com.financetracker.features.module.model.Permission.*;

@Component
@RequiredArgsConstructor
@Profile("!prod")
public class DatabaseSeeder {

    private final Logger logger = Logger.getLogger(String.valueOf(DatabaseSeeder.class));
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final ModuleRepository moduleRepository;
    private final ModuleGroupRepository moduleGroupRepository;
    private final MenuRepository menuRepository;
    private final TransactionRepository transactionRepository;
    private final TransactionCategoryRepository transactionCategoryRepository;
    private final AssetRepository assetRepository;
    private final PasswordEncoder passwordEncoder;

    @EventListener
    @Transactional
    public void seed(ContextRefreshedEvent event) {
        seedModulesTable();
        seedRolesTable();
        seedMenusTable();
        seedUsersTable();

        seedTransactions();
        seedAssets();
    }

    private void seedModulesTable() {
        if (moduleGroupRepository.count() > 0) {
            logger.info("Modules table already seeded. Skipping.");
            return;
        }

        ModuleGroup financialGroup = moduleGroupRepository.save(ModuleGroup.builder().name("Financial").icon("PiggyBank").dashboardUrl("/transactions/overview").build());
        ModuleGroup adminGroup = moduleGroupRepository.save(ModuleGroup.builder().name("Admin").icon("ShieldUser").dashboardUrl("/").build());

        java.util.function.BiConsumer<String, ModuleGroup> createSubModule = (name, group) -> {
            moduleRepository.save(Module.builder().name(name).moduleGroup(group).build());
        };

        createSubModule.accept("DASHBOARD", adminGroup);
        createSubModule.accept("USERS", adminGroup);
        createSubModule.accept("ROLES", adminGroup);
        createSubModule.accept("MENUS", adminGroup);
        createSubModule.accept("ASSETS", financialGroup);
        createSubModule.accept("MODULES", adminGroup);
        createSubModule.accept("TRANSACTIONS", financialGroup);
        createSubModule.accept("MONITORING", adminGroup);
        createSubModule.accept("API-KEYS", null);
        createSubModule.accept("PROFILES", null);
        createSubModule.accept("ACCOUNT", null);
        createSubModule.accept("WEBHOOK", null);
        createSubModule.accept("AUDIT-LOGS", adminGroup);

        logger.info("Modules & ModuleGroups table seeded successfully.");
    }

    private void seedRolesTable() {
        if (roleRepository.count() > 0) {
            logger.info("Roles table already seeded. Skipping.");
            return;
        }

        Role adminRole = Role.builder().name("ADMIN").build();
        Role userRole = Role.builder().name("USER").build();
        Role financialRole = Role.builder().name("FINANCIAL").build();

        List<Module> allModules = moduleRepository.findAll();

        List<RoleModulePermissions> adminPermissions = new ArrayList<>();
        List<RoleModulePermissions> userPermissions = new ArrayList<>();
        List<RoleModulePermissions> financialPermissions = new ArrayList<>();

        for (Module m : allModules) {
            adminPermissions.add(RoleModulePermissions.builder().role(adminRole).module(m)
                    .permissions(new HashSet<>(List.of(CREATE, READ, UPDATE, DELETE))).build());

            if (List.of("DASHBOARD", "API-KEYS", "PROFILES", "ACCOUNT", "WEBHOOK").contains(m.getName())) {
                userPermissions.add(RoleModulePermissions.builder().role(userRole).module(m)
                        .permissions(new HashSet<>(List.of(CREATE, READ, UPDATE, DELETE))).build());
            }

            if (m.getName().equalsIgnoreCase("WEBHOOK")
                    || (m.getModuleGroup() != null && m.getModuleGroup().getName().equalsIgnoreCase("FINANCIAL"))) {
                financialPermissions.add(RoleModulePermissions.builder().role(financialRole).module(m)
                        .permissions(new HashSet<>(List.of(CREATE, READ, UPDATE, DELETE))).build());
            }
        }

        adminRole.setModulePermissions(adminPermissions);
        userRole.setModulePermissions(userPermissions);
        financialRole.setModulePermissions(financialPermissions);

        roleRepository.saveAll(List.of(adminRole, userRole, financialRole));

        logger.info("Roles table seeded successfully.");
    }

    private void seedMenusTable() {
        if (menuRepository.count() > 0) {
            logger.info("Menus table already seeded. Skipping.");
            return;
        }

        java.util.function.Function<String, Module> findModule = name ->
                moduleRepository.findAll().stream()
                        .filter(m -> m.getName().equalsIgnoreCase(name))
                        .findFirst().orElse(null);

        Module dashboardMod = findModule.apply("DASHBOARD");
        Module usersMod = findModule.apply("USERS");
        Module rolesMod = findModule.apply("ROLES");
        Module menusMod = findModule.apply("MENUS");
        Module assetsMod = findModule.apply("ASSETS");
        Module modulesMod = findModule.apply("MODULES");
        Module transactionsMod = findModule.apply("TRANSACTIONS");
        Module monitoringMod = findModule.apply("MONITORING");
        Module auditMod = findModule.apply("AUDIT-LOGS");

        int[] order = {1};
        java.util.function.Function<Menu, Menu> saveMenu = m -> {
            m.setMenuOrder(order[0]++);
            return menuRepository.save(m);
        };

        saveMenu.apply(Menu.builder().name("Landing").path("/").icon("home").module(dashboardMod).build());
        saveMenu.apply(Menu.builder().name("Dashboard").path("/dashboard").icon("dashboard").module(dashboardMod).build());
        saveMenu.apply(Menu.builder().name("Users").path("/users").icon("people").module(usersMod).build());
        saveMenu.apply(Menu.builder().name("Roles").path("/roles").icon("security").module(rolesMod).build());
        saveMenu.apply(Menu.builder().name("Menus").path("/menus").icon("menu").module(menusMod).build());
        saveMenu.apply(Menu.builder().name("Assets").path("/assets").icon("account_balance").module(assetsMod).build());

        Menu modules = saveMenu.apply(Menu.builder().name("Modules").path("/modules").icon("view_module").module(modulesMod).build());
        saveMenu.apply(Menu.builder().name("Module Groups").path("/modules/groups").icon("view_list").parent(modules).module(modulesMod).build());

        Menu transactions = saveMenu.apply(Menu.builder().name("Transactions").path("/transactions").icon("paid").module(transactionsMod).build());
        saveMenu.apply(Menu.builder().name("Overview").path("/transactions/overview").icon("pie_chart").parent(transactions).module(transactionsMod).build());
        saveMenu.apply(Menu.builder().name("Categories").path("/transactions/categories").icon("category").parent(transactions).module(transactionsMod).build());
        saveMenu.apply(Menu.builder().name("Recurring").path("/transactions/recurring").icon("autorenew").parent(transactions).module(transactionsMod).build());
        saveMenu.apply(Menu.builder().name("Reports").path("/transactions/reports").icon("assessment").parent(transactions).module(transactionsMod).build());
        saveMenu.apply(Menu.builder().name("Integrations").path("/transactions/integrations").icon("integration_instructions").parent(transactions).module(transactionsMod).build());

        Menu monitoring = saveMenu.apply(Menu.builder().name("Monitoring").path("#").icon("monitor").module(monitoringMod).build());
        saveMenu.apply(Menu.builder().name("Server").path("/monitoring/server").icon("dns").parent(monitoring).module(monitoringMod).build());
        saveMenu.apply(Menu.builder().name("Audit Logs").path("/monitoring/audit-logs").icon("history").parent(monitoring).module(auditMod).build());

        logger.info("Menus table seeded successfully.");
    }

    private void seedUsersTable() {
        if (userRepository.count() > 0) {
            logger.info("Users table already seeded. Skipping.");
            return;
        }

        Role adminRole = roleRepository.findByName("ADMIN").orElseThrow();
        Role userRole = roleRepository.findByName("USER").orElseThrow();
        Role financialRole = roleRepository.findByName("FINANCIAL").orElseThrow();

        var admin = User.builder()
                .id(UUID.randomUUID())
                .username("admin")
                .email("admin@email.com")
                .password(passwordEncoder.encode("password"))
                .roles(new HashSet<>(Set.of(adminRole, financialRole)))
                .build();
        var user = User.builder()
                .id(UUID.randomUUID())
                .username("user")
                .email("user@email.com")
                .password(passwordEncoder.encode("password"))
                .roles(new HashSet<>(Set.of(userRole)))
                .build();
        userRepository.save(admin);
        userRepository.save(user);

        logger.info("Users table seeded successfully.");
    }

    private void seedTransactions() {
        if (transactionRepository.count() > 0) {
            logger.info("Transactions already seeded. Skipping.");
            return;
        }

        User user = userRepository.findByUsername("admin").orElseThrow();

        TransactionCategory foodCat = transactionCategoryRepository.save(TransactionCategory.builder().name("Food & Beverage").icon("restaurant").user(user).build());
        TransactionCategory transportCat = transactionCategoryRepository.save(TransactionCategory.builder().name("Transportation").icon("commute").user(user).build());
        TransactionCategory salaryCat = transactionCategoryRepository.save(TransactionCategory.builder().name("Salary").icon("payments").user(user).build());

        List<Transaction> txs = new ArrayList<>();
        for (int i = 1; i <= 10; i++) {
            boolean isIncome = i % 3 == 0;
            TransactionCategory cat = isIncome ? salaryCat : (i % 2 == 0 ? foodCat : transportCat);
            TransactionType type = isIncome ? TransactionType.INCOME : TransactionType.EXPENSE;

            txs.add(Transaction.builder()
                    .description("Dummy Transaction " + i)
                    .amount(BigDecimal.valueOf(i * 10000))
                    .type(type)
                    .date(LocalDate.now().minusDays(i))
                    .category(cat)
                    .user(user)
                    .build());
        }
        transactionRepository.saveAll(txs);
        logger.info("Transactions seeded successfully.");
    }

    private void seedAssets() {
        if (assetRepository.count() > 0) {
            logger.info("Assets already seeded. Skipping.");
            return;
        }

        User user = userRepository.findByUsername("admin").orElseThrow();
        List<Asset> assets = new ArrayList<>();

        AssetType[] types = AssetType.values();
        for (int i = 1; i <= 10; i++) {
            assets.add(Asset.builder()
                    .name("Dummy Asset " + i)
                    .type(types[i % types.length])
                    .symbol(i % 2 == 0 ? "SYM" + i : null)
                    .quantity(BigDecimal.valueOf(i))
                    .purchasePrice(BigDecimal.valueOf(i * 50000))
                    .currentPrice(BigDecimal.valueOf(i * 55000))
                    .currency("IDR")
                    .purchaseDate(LocalDate.now().minusMonths(i))
                    .user(user)
                    .build());
        }
        assetRepository.saveAll(assets);
        logger.info("Assets seeded successfully.");
    }
}
