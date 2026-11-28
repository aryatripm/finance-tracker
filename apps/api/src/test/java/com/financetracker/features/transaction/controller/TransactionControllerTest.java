package com.financetracker.features.transaction.controller;

import com.financetracker.BaseIntegrationTest;
import com.financetracker.features.role.model.Role;
import com.financetracker.features.role.repository.RoleRepository;
import com.financetracker.features.transaction.model.*;
import com.financetracker.features.transaction.repository.TransactionCategoryRepository;
import com.financetracker.features.transaction.repository.TransactionRepository;
import com.financetracker.features.user.model.User;
import com.financetracker.features.user.repository.UserRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@Transactional
class TransactionControllerTest extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private TransactionCategoryRepository categoryRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    private User testUser;
    private User otherUser;
    private Role testRole;
    private TransactionCategory testCategory;
    private UsernamePasswordAuthenticationToken principal;
    private UsernamePasswordAuthenticationToken otherPrincipal;

    @BeforeEach
    void setUp() {
        testRole = Role.builder().name("USER_" + UUID.randomUUID().toString()).build();
        roleRepository.save(testRole);

        testUser = User.builder()
                .id(UUID.randomUUID())
                .username("testuser")
                .email("test@example.com")
                .password("password")
                .roles(Set.of(testRole))
                .build();
        userRepository.save(testUser);
        principal = new UsernamePasswordAuthenticationToken(testUser, null, java.util.List.of(
                new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_ADMIN"),
                new org.springframework.security.core.authority.SimpleGrantedAuthority("TRANSACTIONS_CREATE"),
                new org.springframework.security.core.authority.SimpleGrantedAuthority("TRANSACTIONS_READ"),
                new org.springframework.security.core.authority.SimpleGrantedAuthority("TRANSACTIONS_UPDATE"),
                new org.springframework.security.core.authority.SimpleGrantedAuthority("TRANSACTIONS_DELETE")
        ));

        otherUser = User.builder()
                .id(UUID.randomUUID())
                .username("otheruser")
                .email("other@example.com")
                .password("password")
                .roles(Set.of(testRole))
                .build();
        userRepository.save(otherUser);
        otherPrincipal = new UsernamePasswordAuthenticationToken(otherUser, null, java.util.List.of(
                new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_ADMIN"),
                new org.springframework.security.core.authority.SimpleGrantedAuthority("TRANSACTIONS_CREATE"),
                new org.springframework.security.core.authority.SimpleGrantedAuthority("TRANSACTIONS_READ"),
                new org.springframework.security.core.authority.SimpleGrantedAuthority("TRANSACTIONS_UPDATE"),
                new org.springframework.security.core.authority.SimpleGrantedAuthority("TRANSACTIONS_DELETE")
        ));

        testCategory = TransactionCategory.builder()
                .name("Food")
                .user(testUser)
                .build();
        categoryRepository.save(testCategory);
    }

    @Test
    void testCreateTransactionSuccess() throws Exception {
        CreateTransactionRequest request = CreateTransactionRequest.builder()
                .amount("100.00")
                .description("Lunch")
                .date(LocalDate.now())
                .type("EXPENSE")
                .categoryId(testCategory.getId())
                .build();

        mockMvc.perform(post("/api/v1/transactions/")
                .with(SecurityMockMvcRequestPostProcessors.authentication(principal))
                .with(SecurityMockMvcRequestPostProcessors.csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.amount").value("100.00"))
                .andExpect(jsonPath("$.data.description").value("Lunch"));
    }

    @Test
    void testCreateTransactionValidationFailed() throws Exception {
        CreateTransactionRequest request = CreateTransactionRequest.builder()
                .amount("100.00")
                .build();

        mockMvc.perform(post("/api/v1/transactions/")
                .with(SecurityMockMvcRequestPostProcessors.authentication(principal))
                .with(SecurityMockMvcRequestPostProcessors.csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testGetTransactionSuccess() throws Exception {
        Transaction transaction = Transaction.builder()
                .amount(new BigDecimal("50.00"))
                .description("Dinner")
                .date(LocalDate.now())
                .type(TransactionType.EXPENSE)
                .category(testCategory)
                .user(testUser)
                .build();
        transactionRepository.save(transaction);

        mockMvc.perform(get("/api/v1/transactions/" + transaction.getId())
                .with(SecurityMockMvcRequestPostProcessors.authentication(principal)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.id").value(transaction.getId()));
    }

    @Test
    void testGetTransactionForbidden() throws Exception {
        Transaction transaction = Transaction.builder()
                .amount(new BigDecimal("50.00"))
                .description("Dinner")
                .date(LocalDate.now())
                .type(TransactionType.EXPENSE)
                .category(testCategory)
                .user(testUser)
                .build();
        transactionRepository.save(transaction);

        mockMvc.perform(get("/api/v1/transactions/" + transaction.getId())
                .with(SecurityMockMvcRequestPostProcessors.authentication(otherPrincipal)))
                .andExpect(status().isForbidden());
    }

    @Test
    void testUpdateTransactionSuccess() throws Exception {
        Transaction transaction = Transaction.builder()
                .amount(new BigDecimal("50.00"))
                .description("Dinner")
                .date(LocalDate.now())
                .type(TransactionType.EXPENSE)
                .category(testCategory)
                .user(testUser)
                .build();
        transactionRepository.save(transaction);

        UpdateTransactionRequest request = UpdateTransactionRequest.builder()
                .amount("75.00")
                .description("Expensive Dinner")
                .type("EXPENSE")
                .build();

        mockMvc.perform(put("/api/v1/transactions/" + transaction.getId())
                .with(SecurityMockMvcRequestPostProcessors.authentication(principal))
                .with(SecurityMockMvcRequestPostProcessors.csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.amount").value("75.00"))
                .andExpect(jsonPath("$.data.description").value("Expensive Dinner"));
    }

    @Test
    void testDeleteTransactionSuccess() throws Exception {
        Transaction transaction = Transaction.builder()
                .amount(new BigDecimal("50.00"))
                .description("Dinner")
                .date(LocalDate.now())
                .type(TransactionType.EXPENSE)
                .category(testCategory)
                .user(testUser)
                .build();
        transactionRepository.save(transaction);

        mockMvc.perform(delete("/api/v1/transactions/" + transaction.getId())
                .with(SecurityMockMvcRequestPostProcessors.authentication(principal))
                .with(SecurityMockMvcRequestPostProcessors.csrf()))
                .andExpect(status().isOk());
    }

    @Test
    void testCreateBulkTransactionRespectsCategory() throws Exception {
        CreateBulkTransactionRequest bulkRequest = CreateBulkTransactionRequest.builder()
                .transactions(java.util.List.of(
                        CreateTransactionRequest.builder()
                                .amount("45000.00")
                                .description("McDonald's Sarinah")
                                .date(LocalDate.now())
                                .type("EXPENSE")
                                .categoryId(testCategory.getId())
                                .build(),
                        CreateTransactionRequest.builder()
                                .amount("15000.00")
                                .description("Parkir")
                                .date(LocalDate.now())
                                .type("EXPENSE")
                                .categoryId(null)
                                .build()
                ))
                .build();

        mockMvc.perform(post("/api/v1/transactions/bulk")
                .with(SecurityMockMvcRequestPostProcessors.authentication(principal))
                .with(SecurityMockMvcRequestPostProcessors.csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(bulkRequest)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].category.id").value(testCategory.getId()))
                .andExpect(jsonPath("$.data[0].category.name").value("Food"))
                .andExpect(jsonPath("$.data[1].category").doesNotExist());
    }

    @Test
    void testListTransactionsWithFilters() throws Exception {
        Transaction tx1 = Transaction.builder()
                .amount(new BigDecimal("100.00"))
                .description("Salary")
                .date(LocalDate.of(2026, 11, 1))
                .type(TransactionType.INCOME)
                .category(testCategory)
                .user(testUser)
                .build();
        Transaction tx2 = Transaction.builder()
                .amount(new BigDecimal("50.00"))
                .description("Coffee Lunch")
                .date(LocalDate.of(2026, 11, 15))
                .type(TransactionType.EXPENSE)
                .category(testCategory)
                .user(testUser)
                .build();
        transactionRepository.saveAll(java.util.List.of(tx1, tx2));

        // Test filter by type
        mockMvc.perform(get("/api/v1/transactions/?filter=type eq INCOME")
                .with(SecurityMockMvcRequestPostProcessors.authentication(principal)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].description").value("Salary"));

        // Test filter by date range and type
        mockMvc.perform(get("/api/v1/transactions/?filter=type eq EXPENSE and date ge 2026-11-10 and date le 2026-11-20")
                .with(SecurityMockMvcRequestPostProcessors.authentication(principal)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].description").value("Coffee Lunch"));

        // Test filter by category id
        mockMvc.perform(get("/api/v1/transactions/?filter=category.id eq " + testCategory.getId())
                .with(SecurityMockMvcRequestPostProcessors.authentication(principal)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(2));

        // Test filter by description with spaces and quotes
        mockMvc.perform(get("/api/v1/transactions/?filter=description lk \"Coffee Lunch\"")
                .with(SecurityMockMvcRequestPostProcessors.authentication(principal)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1))
                .andExpect(jsonPath("$.data[0].description").value("Coffee Lunch"));
    }
}
