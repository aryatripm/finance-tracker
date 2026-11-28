package com.financetracker.features.transaction.service;

import com.financetracker.BaseIntegrationTest;
import com.financetracker.features.role.model.Role;
import com.financetracker.features.role.repository.RoleRepository;
import com.financetracker.features.transaction.model.Transaction;
import com.financetracker.features.transaction.model.TransactionCategory;
import com.financetracker.features.transaction.model.TransactionType;
import com.financetracker.features.transaction.repository.TransactionCategoryRepository;
import com.financetracker.features.transaction.repository.TransactionRepository;
import com.financetracker.features.user.model.User;
import com.financetracker.features.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@Transactional
class TransactionCategoryMatchingServiceTest extends BaseIntegrationTest {

    @Autowired
    private TransactionCategoryMatchingService matchingService;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private TransactionCategoryRepository categoryRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    private User testUser;
    private User otherUser;
    private TransactionCategory foodCategory;
    private TransactionCategory shoppingCategory;

    @BeforeEach
    void setUp() {
        Role role = roleRepository.save(Role.builder()
                .name("ROLE_USER_" + UUID.randomUUID())
                .build());

        testUser = userRepository.save(User.builder()
                .id(UUID.randomUUID())
                .username("user1_" + UUID.randomUUID())
                .email("user1_" + UUID.randomUUID() + "@example.com")
                .password("password")
                .roles(Set.of(role))
                .build());

        otherUser = userRepository.save(User.builder()
                .id(UUID.randomUUID())
                .username("user2_" + UUID.randomUUID())
                .email("user2_" + UUID.randomUUID() + "@example.com")
                .password("password")
                .roles(Set.of(role))
                .build());

        foodCategory = categoryRepository.save(TransactionCategory.builder()
                .name("Food & Beverage")
                .user(testUser)
                .build());

        shoppingCategory = categoryRepository.save(TransactionCategory.builder()
                .name("Shopping")
                .user(testUser)
                .build());
    }

    @Test
    void findMatchingCategory_exactMatch() {
        transactionRepository.save(Transaction.builder()
                .description("Starbucks")
                .amount(new BigDecimal("50000"))
                .date(LocalDate.now())
                .type(TransactionType.EXPENSE)
                .category(foodCategory)
                .user(testUser)
                .build());

        Optional<TransactionCategory> result = matchingService.findMatchingCategory(testUser, "Starbucks");
        assertTrue(result.isPresent());
        assertEquals(foodCategory.getId(), result.get().getId());
    }

    @Test
    void findMatchingCategory_exactMatchCaseInsensitiveAndTrim() {
        transactionRepository.save(Transaction.builder()
                .description("Starbucks Coffee")
                .amount(new BigDecimal("50000"))
                .date(LocalDate.now())
                .type(TransactionType.EXPENSE)
                .category(foodCategory)
                .user(testUser)
                .build());

        Optional<TransactionCategory> result = matchingService.findMatchingCategory(testUser, "  starbucks coffee  ");
        assertTrue(result.isPresent());
        assertEquals(foodCategory.getId(), result.get().getId());
    }

    @Test
    void findMatchingCategory_primarySegmentMatch() {
        transactionRepository.save(Transaction.builder()
                .description("Indomaret")
                .amount(new BigDecimal("25000"))
                .date(LocalDate.now())
                .type(TransactionType.EXPENSE)
                .category(shoppingCategory)
                .user(testUser)
                .build());

        // Parsed email description with " - QRIS"
        Optional<TransactionCategory> result = matchingService.findMatchingCategory(testUser, "Indomaret - QRIS");
        assertTrue(result.isPresent());
        assertEquals(shoppingCategory.getId(), result.get().getId());
    }

    @Test
    void findMatchingCategory_similarMerchantMatch() {
        transactionRepository.save(Transaction.builder()
                .description("Kopi Kenangan")
                .amount(new BigDecimal("22000"))
                .date(LocalDate.now())
                .type(TransactionType.EXPENSE)
                .category(foodCategory)
                .user(testUser)
                .build());

        // Branch name added in parsed email
        Optional<TransactionCategory> result = matchingService.findMatchingCategory(testUser, "KOPI KENANGAN TEBET - QRIS");
        assertTrue(result.isPresent());
        assertEquals(foodCategory.getId(), result.get().getId());
    }

    @Test
    void findMatchingCategory_punctuationAndSpacingDifference() {
        transactionRepository.save(Transaction.builder()
                .description("McDonalds")
                .amount(new BigDecimal("60000"))
                .date(LocalDate.now())
                .type(TransactionType.EXPENSE)
                .category(foodCategory)
                .user(testUser)
                .build());

        Optional<TransactionCategory> result = matchingService.findMatchingCategory(testUser, "McDonald's Sarinah - QRIS");
        assertTrue(result.isPresent());
        assertEquals(foodCategory.getId(), result.get().getId());
    }

    @Test
    void findMatchingCategory_unrelatedTransaction_returnsEmpty() {
        transactionRepository.save(Transaction.builder()
                .description("Indomaret")
                .amount(new BigDecimal("25000"))
                .date(LocalDate.now())
                .type(TransactionType.EXPENSE)
                .category(shoppingCategory)
                .user(testUser)
                .build());

        Optional<TransactionCategory> result = matchingService.findMatchingCategory(testUser, "Tokopedia");
        assertTrue(result.isEmpty());
    }

    @Test
    void findMatchingCategory_userIsolation() {
        TransactionCategory otherUserCategory = categoryRepository.save(TransactionCategory.builder()
                .name("Other User Cat")
                .user(otherUser)
                .build());

        transactionRepository.save(Transaction.builder()
                .description("Starbucks")
                .amount(new BigDecimal("50000"))
                .date(LocalDate.now())
                .type(TransactionType.EXPENSE)
                .category(otherUserCategory)
                .user(otherUser)
                .build());

        // testUser searches for Starbucks -> should NOT get otherUser's category
        Optional<TransactionCategory> result = matchingService.findMatchingCategory(testUser, "Starbucks");
        assertTrue(result.isEmpty());
    }

    @Test
    void findMatchingCategory_picksLatestTransactionCategory() {
        // Old category
        transactionRepository.save(Transaction.builder()
                .description("Grab")
                .amount(new BigDecimal("20000"))
                .date(LocalDate.now().minusDays(30))
                .type(TransactionType.EXPENSE)
                .category(shoppingCategory)
                .user(testUser)
                .build());

        // New recategorized transaction
        transactionRepository.save(Transaction.builder()
                .description("Grab")
                .amount(new BigDecimal("25000"))
                .date(LocalDate.now().minusDays(1))
                .type(TransactionType.EXPENSE)
                .category(foodCategory)
                .user(testUser)
                .build());

        Optional<TransactionCategory> result = matchingService.findMatchingCategory(testUser, "Grab");
        assertTrue(result.isPresent());
        assertEquals(foodCategory.getId(), result.get().getId());
    }

    @Test
    void findMatchingCategory_transferWithItemNote_matchesCategoryFromNote() {
        // User previously created a transaction for "Kopi"
        transactionRepository.save(Transaction.builder()
                .description("Kopi")
                .amount(new BigDecimal("18000"))
                .date(LocalDate.now().minusDays(3))
                .type(TransactionType.EXPENSE)
                .category(foodCategory)
                .user(testUser)
                .build());

        // Incoming transfer to friend with item note "kopi"
        Optional<TransactionCategory> result = matchingService.findMatchingCategory(
                testUser, "Transfer ke rekening BCA - MARISTO PANE - kopi"
        );
        assertTrue(result.isPresent(), "Category should be inferred from the item note segment");
        assertEquals(foodCategory.getId(), result.get().getId());
    }

    @Test
    void findMatchingCategory_reversedFormatAndTrigramTypo() {
        transactionRepository.save(Transaction.builder()
                .description("Bergabunglah Crispynes")
                .amount(new BigDecimal("35000"))
                .date(LocalDate.now().minusDays(5))
                .type(TransactionType.EXPENSE)
                .category(foodCategory)
                .user(testUser)
                .build());

        // Typo: "cryspines"
        Optional<TransactionCategory> result = matchingService.findMatchingCategory(
                testUser, "Bergabunglah cryspines"
        );
        assertTrue(result.isPresent());
        assertEquals(foodCategory.getId(), result.get().getId());
    }

    @Test
    void createBatchMatcher_matchesMultipleItemsAndMemoizes() {
        transactionRepository.save(Transaction.builder()
                .description("McDonalds")
                .amount(new BigDecimal("50000"))
                .date(LocalDate.now().minusDays(2))
                .type(TransactionType.EXPENSE)
                .category(foodCategory)
                .user(testUser)
                .build());

        transactionRepository.save(Transaction.builder()
                .description("ZARA Grand Indonesia")
                .amount(new BigDecimal("699000"))
                .date(LocalDate.now().minusDays(3))
                .type(TransactionType.EXPENSE)
                .category(shoppingCategory)
                .user(testUser)
                .build());

        var matcher = matchingService.createBatchMatcher(testUser);

        // 1. Matches first item
        Optional<TransactionCategory> res1 = matcher.match("McDonald's Sarinah - QRIS");
        assertTrue(res1.isPresent());
        assertEquals(foodCategory.getId(), res1.get().getId());

        // 2. Matches repeated item from cache / memoized
        Optional<TransactionCategory> res1Repeat = matcher.match("McDonald's Sarinah - QRIS");
        assertTrue(res1Repeat.isPresent());
        assertEquals(foodCategory.getId(), res1Repeat.get().getId());

        // 3. Matches second distinct item
        Optional<TransactionCategory> res2 = matcher.match("ZARA Senayan City");
        assertTrue(res2.isPresent());
        assertEquals(shoppingCategory.getId(), res2.get().getId());

        // 4. Unmatched item returns empty
        Optional<TransactionCategory> res3 = matcher.match("Unknown Random Store 12345");
        assertTrue(res3.isEmpty());
    }
}
