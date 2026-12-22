package com.financetracker.features.transaction.service;

import com.financetracker.BaseIntegrationTest;
import com.financetracker.features.role.model.Role;
import com.financetracker.features.role.repository.RoleRepository;
import com.financetracker.features.transaction.model.*;
import com.financetracker.features.transaction.repository.RecurringTransactionRepository;
import com.financetracker.features.transaction.repository.TransactionCategoryRepository;
import com.financetracker.features.transaction.repository.TransactionRepository;
import com.financetracker.features.user.model.User;
import com.financetracker.features.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDate;
import java.util.UUID;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@Transactional
class TransactionServiceTest extends BaseIntegrationTest {

    @Autowired
    private TransactionService transactionService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private TransactionCategoryRepository categoryRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private RecurringTransactionRepository recurringTransactionRepository;

    private User testUser;
    private User otherUser;
    private Role testRole;
    private TransactionCategory testCategory;
    private Principal principal;
    private Principal otherPrincipal;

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
    void testCreateTransactionSuccess() {
        CreateTransactionRequest request = CreateTransactionRequest.builder()
                .amount("100.00")
                .description("Lunch")
                .date(LocalDate.now())
                .type("EXPENSE")
                .categoryId(testCategory.getId())
                .build();

        TransactionResponse response = transactionService.create(request, principal);

        assertNotNull(response);
        assertNotNull(response.getId());
        assertEquals("100.00", response.getAmount());
        assertEquals("Lunch", response.getDescription());
        assertEquals("EXPENSE", response.getType());
    }

    @Test
    void testCreateTransactionValidationFailed() {
        CreateTransactionRequest request = CreateTransactionRequest.builder()
                .amount("100.00")
                .build();

        assertThrows(jakarta.validation.ConstraintViolationException.class, () -> {
            transactionService.create(request, principal);
        });
    }

    @Test
    void testGetTransactionSuccess() {
        Transaction transaction = Transaction.builder()
                .amount(new BigDecimal("50.00"))
                .description("Dinner")
                .date(LocalDate.now())
                .type(TransactionType.EXPENSE)
                .category(testCategory)
                .user(testUser)
                .build();
        transactionRepository.save(transaction);

        TransactionResponse response = transactionService.get(transaction.getId(), principal);

        assertNotNull(response);
        assertEquals(transaction.getId(), response.getId());
    }

    @Test
    void testGetTransactionForbidden() {
        Transaction transaction = Transaction.builder()
                .amount(new BigDecimal("50.00"))
                .description("Dinner")
                .date(LocalDate.now())
                .type(TransactionType.EXPENSE)
                .category(testCategory)
                .user(testUser)
                .build();
        transactionRepository.save(transaction);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> {
            transactionService.get(transaction.getId(), otherPrincipal);
        });

        assertEquals(403, ex.getStatusCode().value());
    }

    @Test
    void testUpdateTransactionSuccess() {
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

        TransactionResponse response = transactionService.update(transaction.getId(), request, principal);

        assertNotNull(response);
        assertEquals("75.00", response.getAmount());
        assertEquals("Expensive Dinner", response.getDescription());
    }

    @Test
    void testDeleteTransactionSuccess() {
        Transaction transaction = Transaction.builder()
                .amount(new BigDecimal("50.00"))
                .description("Dinner")
                .date(LocalDate.now())
                .type(TransactionType.EXPENSE)
                .category(testCategory)
                .user(testUser)
                .build();
        transactionRepository.save(transaction);

        transactionService.delete(transaction.getId(), principal);

        assertTrue(transactionRepository.findById(transaction.getId()).isEmpty());
    }

    @Test
    void testCreateBulkRespectsExplicitCategoryAndNull() {
        // Seed past transaction - should NOT override null category in bulk create
        transactionRepository.save(Transaction.builder()
                .amount(new BigDecimal("50000.00"))
                .description("McDonalds")
                .date(LocalDate.now().minusDays(1))
                .type(TransactionType.EXPENSE)
                .category(testCategory)
                .user(testUser)
                .build());

        TransactionCategory transportCategory = categoryRepository.save(TransactionCategory.builder()
                .name("Transport")
                .user(testUser)
                .build());

        CreateBulkTransactionRequest bulkRequest = CreateBulkTransactionRequest.builder()
                .transactions(java.util.List.of(
                        // 1. null categoryId -> should remain null (respect user input)
                        CreateTransactionRequest.builder()
                                .amount("45000.00")
                                .description("McDonald's Sarinah - QRIS")
                                .date(LocalDate.now())
                                .type("EXPENSE")
                                .categoryId(null)
                                .build(),
                        // 2. explicit categoryId -> should use Transport
                        CreateTransactionRequest.builder()
                                .amount("25000.00")
                                .description("Grab Ride")
                                .date(LocalDate.now())
                                .type("EXPENSE")
                                .categoryId(transportCategory.getId())
                                .build()
                ))
                .build();

        java.util.List<TransactionResponse> responses = transactionService.createBulk(bulkRequest, principal);

        assertEquals(2, responses.size());

        // 1. Remains null because user provided null categoryId
        assertNull(responses.get(0).getCategory(), "Item with null categoryId should remain null in bulk create");

        // 2. Explicitly categorized
        assertNotNull(responses.get(1).getCategory());
        assertEquals(transportCategory.getId(), responses.get(1).getCategory().getId());
        assertEquals("Transport", responses.get(1).getCategory().getName());
    }

    @Test
    void testCreateBulkWithZeroCategoryIdTreatedAsUncategorized() {
        CreateBulkTransactionRequest bulkRequest = CreateBulkTransactionRequest.builder()
                .transactions(java.util.List.of(
                        CreateTransactionRequest.builder()
                                .amount("50000.00")
                                .description("Uncategorized Transfer")
                                .date(LocalDate.now())
                                .type("EXPENSE")
                                .categoryId(0)
                                .build(),
                        CreateTransactionRequest.builder()
                                .amount("75000.00")
                                .description("Lunch")
                                .date(LocalDate.now())
                                .type("EXPENSE")
                                .categoryId(testCategory.getId())
                                .build()
                ))
                .build();

        java.util.List<TransactionResponse> responses = transactionService.createBulk(bulkRequest, principal);

        assertEquals(2, responses.size());
        assertNull(responses.get(0).getCategory(), "Item with categoryId=0 should be treated as uncategorized (null)");
        assertNotNull(responses.get(1).getCategory());
        assertEquals(testCategory.getId(), responses.get(1).getCategory().getId());
    }

    @Test
    void testCreateBulkForbiddenCategory() {
        TransactionCategory otherCategory = categoryRepository.save(TransactionCategory.builder()
                .name("Secret")
                .user(otherUser)
                .build());

        CreateBulkTransactionRequest bulkRequest = CreateBulkTransactionRequest.builder()
                .transactions(java.util.List.of(
                        CreateTransactionRequest.builder()
                                .amount("10000.00")
                                .description("Test")
                                .date(LocalDate.now())
                                .type("EXPENSE")
                                .categoryId(otherCategory.getId())
                                .build()
                ))
                .build();

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () -> {
            transactionService.createBulk(bulkRequest, principal);
        });

        assertEquals(403, ex.getStatusCode().value());
    }

    @Test
    void testGetOverviewWithNullCategoryTransaction() {
        transactionRepository.save(Transaction.builder()
                .description("Lunch")
                .amount(new BigDecimal("25000.00"))
                .type(TransactionType.EXPENSE)
                .date(LocalDate.now())
                .category(testCategory)
                .user(testUser)
                .build());

        transactionRepository.save(Transaction.builder()
                .description("Uncategorized Expense")
                .amount(new BigDecimal("15000.00"))
                .type(TransactionType.EXPENSE)
                .date(LocalDate.now())
                .category(null)
                .user(testUser)
                .build());

        assertDoesNotThrow(() -> {
            TransactionOverviewResponse overview = transactionService.getOverview(principal);
            assertNotNull(overview);
            assertEquals(2, overview.getTotalTodayTransactions());
            assertEquals("40000.00", overview.getTotalTodayExpense());
        });
    }

    @Test
    void testGetOverviewCalculatesYesterdayMetrics() {
        LocalDate yesterday = LocalDate.now().minusDays(1);
        transactionRepository.save(Transaction.builder()
                .description("Yesterday Salary")
                .amount(new BigDecimal("100000.00"))
                .type(TransactionType.INCOME)
                .date(yesterday)
                .category(testCategory)
                .user(testUser)
                .build());
        transactionRepository.save(Transaction.builder()
                .description("Yesterday Coffee")
                .amount(new BigDecimal("25000.00"))
                .type(TransactionType.EXPENSE)
                .date(yesterday)
                .category(testCategory)
                .user(testUser)
                .build());

        TransactionOverviewResponse overview = transactionService.getOverview(principal);

        assertEquals(2, overview.getYesterdayTransactions());
        assertEquals("100000.00", overview.getYesterdayIncome());
        assertEquals("25000.00", overview.getYesterdayExpense());
    }

    @Test
    void testCreateTransaction_ForbiddenRecurringOwnedByOtherUser() {
        RecurringTransaction otherRecurring = recurringTransactionRepository.save(RecurringTransaction.builder()
                .name("Other Rent")
                .period(RecurrencePeriod.MONTHLY)
                .frequency(1)
                .startDate(LocalDate.now())
                .user(otherUser)
                .build());

        CreateTransactionRequest request = CreateTransactionRequest.builder()
                .amount("100.00")
                .description("Rent")
                .date(LocalDate.now())
                .type("EXPENSE")
                .recurringId(otherRecurring.getId())
                .build();

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                transactionService.create(request, principal)
        );
        assertEquals(403, ex.getStatusCode().value());
    }

    @Test
    void testUpdateTransaction_ForbiddenCategoryAndRecurringOwnedByOtherUser() {
        Transaction existing = transactionRepository.save(Transaction.builder()
                .amount(new BigDecimal("100.00"))
                .description("Lunch")
                .date(LocalDate.now())
                .type(TransactionType.EXPENSE)
                .category(testCategory)
                .user(testUser)
                .build());

        TransactionCategory otherCategory = categoryRepository.save(TransactionCategory.builder()
                .name("Other Secret")
                .user(otherUser)
                .build());

        RecurringTransaction otherRecurring = recurringTransactionRepository.save(RecurringTransaction.builder()
                .name("Other Sub")
                .period(RecurrencePeriod.MONTHLY)
                .frequency(1)
                .startDate(LocalDate.now())
                .user(otherUser)
                .build());

        ResponseStatusException catEx = assertThrows(ResponseStatusException.class, () ->
                transactionService.update(existing.getId(), UpdateTransactionRequest.builder()
                        .description("Lunch")
                        .amount("100.00")
                        .type("EXPENSE")
                        .date(LocalDate.now())
                        .categoryId(otherCategory.getId())
                        .build(), principal)
        );
        assertEquals(403, catEx.getStatusCode().value());

        ResponseStatusException recEx = assertThrows(ResponseStatusException.class, () ->
                transactionService.update(existing.getId(), UpdateTransactionRequest.builder()
                        .description("Lunch")
                        .amount("100.00")
                        .type("EXPENSE")
                        .date(LocalDate.now())
                        .recurringId(otherRecurring.getId())
                        .build(), principal)
        );
        assertEquals(403, recEx.getStatusCode().value());
    }
}
