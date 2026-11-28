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

import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@Transactional
class TransactionReportServiceTest extends BaseIntegrationTest {

    @Autowired
    private TransactionReportService service;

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
    private Principal principal;

    @BeforeEach
    void setUp() {
        Role testRole = Role.builder().name("USER_" + UUID.randomUUID().toString()).build();
        roleRepository.save(testRole);

        testUser = User.builder()
                .id(UUID.randomUUID())
                .username("reportuser_" + UUID.randomUUID().toString().substring(0, 8))
                .email("report_" + UUID.randomUUID().toString().substring(0, 8) + "@example.com")
                .password("password")
                .roles(Set.of(testRole))
                .build();
        userRepository.save(testUser);

        principal = new UsernamePasswordAuthenticationToken(testUser, null, java.util.List.of(
                new org.springframework.security.core.authority.SimpleGrantedAuthority("ROLE_ADMIN"),
                new org.springframework.security.core.authority.SimpleGrantedAuthority("TRANSACTIONS_READ")
        ));
    }

    @Test
    void testGetReportWithComparisonSummaryAndAverages() {
        int year = 2026;
        int month = 10;

        // Categories with budget
        TransactionCategory catFood = categoryRepository.save(TransactionCategory.builder()
                .name("Food")
                .icon("utensils")
                .budget(new BigDecimal("4000.00"))
                .user(testUser)
                .build());

        TransactionCategory catRent = categoryRepository.save(TransactionCategory.builder()
                .name("Rent")
                .icon("home")
                .budget(new BigDecimal("6000.00"))
                .user(testUser)
                .build());

        // Previous month (2026-09)
        // Income: 1000.00, Expense: 400.00 -> Net: 600.00
        Transaction prevIncome = Transaction.builder()
                .amount(new BigDecimal("1000.00"))
                .description("Prev Salary")
                .date(LocalDate.of(2026, 9, 15))
                .type(TransactionType.INCOME)
                .user(testUser)
                .build();
        Transaction prevExpense = Transaction.builder()
                .amount(new BigDecimal("400.00"))
                .description("Prev Rent")
                .date(LocalDate.of(2026, 9, 20))
                .type(TransactionType.EXPENSE)
                .category(catRent)
                .user(testUser)
                .build();
        transactionRepository.save(prevIncome);
        transactionRepository.save(prevExpense);

        // Current month (2026-10) - 31 days
        // Income: 1500.00 -> Income growth: (1500 - 1000) / 1000 * 100 = 50.0%
        // Expense 1: 300.00, Expense 2: 300.00 -> Total Expense: 600.00
        // Expense growth: (600 - 400) / 400 * 100 = 50.0%
        // Net: 1500 - 600 = 900.00 -> Net growth: (900 - 600) / 600 * 100 = 50.0%
        Transaction currIncome = Transaction.builder()
                .amount(new BigDecimal("1500.00"))
                .description("Curr Salary")
                .date(LocalDate.of(2026, 10, 5))
                .type(TransactionType.INCOME)
                .user(testUser)
                .build();
        Transaction currExpense1 = Transaction.builder()
                .amount(new BigDecimal("300.00"))
                .description("Curr Groceries")
                .date(LocalDate.of(2026, 10, 10))
                .type(TransactionType.EXPENSE)
                .category(catFood)
                .user(testUser)
                .build();
        Transaction currExpense2 = Transaction.builder()
                .amount(new BigDecimal("300.00"))
                .description("Curr Utilities")
                .date(LocalDate.of(2026, 10, 15))
                .type(TransactionType.EXPENSE)
                .category(catFood)
                .user(testUser)
                .build();
        transactionRepository.save(currIncome);
        transactionRepository.save(currExpense1);
        transactionRepository.save(currExpense2);

        // Recurring transaction
        RecurringTransaction rt = recurringTransactionRepository.save(RecurringTransaction.builder()
                .name("Netflix")
                .period(RecurrencePeriod.MONTHLY)
                .frequency(1)
                .startDate(LocalDate.of(2026, 1, 1))
                .user(testUser)
                .build());

        TransactionReportResponse response = service.get(month, year, principal);

        assertNotNull(response);
        assertEquals(month, response.getMonth());
        assertEquals(year, response.getYear());
        assertEquals("1500.00", response.getTotalIncome());
        assertEquals("600.00", response.getTotalExpense());
        assertEquals("900.00", response.getTotal());

        // Comparison
        assertNotNull(response.getComparison());
        assertEquals(50.0, response.getComparison().getIncomeGrowthPercentage());
        assertEquals(50.0, response.getComparison().getExpenseGrowthPercentage());
        assertEquals(50.0, response.getComparison().getNetGrowthPercentage());
        assertEquals("1000.00", response.getComparison().getPreviousMonthIncome());
        assertEquals("400.00", response.getComparison().getPreviousMonthExpense());
        assertEquals("600.00", response.getComparison().getPreviousMonthTotal());

        // Summary Counts
        assertNotNull(response.getSummaryCounts());
        assertEquals(3, response.getSummaryCounts().getTotalTransactions());
        assertEquals(1, response.getSummaryCounts().getIncomeTransactions());
        assertEquals(2, response.getSummaryCounts().getExpenseTransactions());

        // Averages (October has 31 days)
        // 600.00 / 31 = 19.35
        // 1500.00 / 31 = 48.39
        assertNotNull(response.getAverages());
        assertEquals("19.35", response.getAverages().getDailyAverageExpense());
        assertEquals("48.39", response.getAverages().getDailyAverageIncome());

        // Categories & Allocation Percentage
        assertNotNull(response.getCategories());
        assertEquals(2, response.getCategories().size());
        TransactionCategoryResponse foodResp = response.getCategories().stream().filter(c -> c.getName().equals("Food")).findFirst().orElseThrow();
        assertEquals(40.0, foodResp.getAllocationPercentage());
        assertEquals("utensils", foodResp.getIcon());
        TransactionCategoryResponse rentResp = response.getCategories().stream().filter(c -> c.getName().equals("Rent")).findFirst().orElseThrow();
        assertEquals(60.0, rentResp.getAllocationPercentage());
        assertEquals("home", rentResp.getIcon());

        // Biggest Transactions (includes both income and expense, sorted descending by amount)
        assertNotNull(response.getBiggestTransactions());
        assertEquals(3, response.getBiggestTransactions().size());
        assertEquals("1500.00", response.getBiggestTransactions().get(0).getAmount());
        assertEquals("INCOME", response.getBiggestTransactions().get(0).getType());

        // Recurring Transactions
        assertNotNull(response.getRecurringTransactions());
        assertEquals(1, response.getRecurringTransactions().size());
        assertEquals("Netflix", response.getRecurringTransactions().get(0).getName());

        // Daily Cash Flow (31 days)
        assertNotNull(response.getDailyCashFlow());
        assertEquals(31, response.getDailyCashFlow().size());
        assertEquals("2026-10-01", response.getDailyCashFlow().get(0).getDate());
        assertEquals(BigDecimal.ZERO, response.getDailyCashFlow().get(0).getIncome());
        assertEquals("2026-10-05", response.getDailyCashFlow().get(4).getDate());
        assertEquals(new BigDecimal("1500.00"), response.getDailyCashFlow().get(4).getIncome());
        assertEquals(new BigDecimal("1500.00"), response.getDailyCashFlow().get(4).getNet());
    }

    @Test
    void testGetReportWithZeroPreviousMonth() {
        int year = 2026;
        int month = 5;

        // Current month with income and expense but no previous month
        Transaction currIncome = Transaction.builder()
                .amount(new BigDecimal("500.00"))
                .description("Salary")
                .date(LocalDate.of(2026, 5, 1))
                .type(TransactionType.INCOME)
                .user(testUser)
                .build();
        transactionRepository.save(currIncome);

        TransactionReportResponse response = service.get(month, year, principal);

        assertNotNull(response);
        assertNotNull(response.getComparison());
        assertEquals(100.0, response.getComparison().getIncomeGrowthPercentage());
        assertEquals(0.0, response.getComparison().getExpenseGrowthPercentage());
        assertEquals(100.0, response.getComparison().getNetGrowthPercentage());
        assertEquals("0", response.getComparison().getPreviousMonthIncome());
        assertEquals("0", response.getComparison().getPreviousMonthExpense());
        assertEquals("0", response.getComparison().getPreviousMonthTotal());
    }

    @Test
    void testGetTransactionsChartDailyWeeklyMonthly() {
        int year = 2026;
        int month = 10;

        TransactionCategory cat = categoryRepository.save(TransactionCategory.builder()
                .name("Food")
                .user(testUser)
                .build());

        transactionRepository.save(Transaction.builder()
                .amount(new BigDecimal("1000.00"))
                .description("Pay")
                .date(LocalDate.of(2026, 10, 1))
                .type(TransactionType.INCOME)
                .category(cat)
                .user(testUser)
                .build());

        transactionRepository.save(Transaction.builder()
                .amount(new BigDecimal("200.00"))
                .description("Snack")
                .date(LocalDate.of(2026, 10, 2))
                .type(TransactionType.EXPENSE)
                .category(cat)
                .user(testUser)
                .build());

        transactionRepository.save(Transaction.builder()
                .amount(new BigDecimal("500.00"))
                .description("Dinner")
                .date(LocalDate.of(2026, 10, 10))
                .type(TransactionType.EXPENSE)
                .category(cat)
                .user(testUser)
                .build());

        // Daily
        List<TransactionChartResponse> dailyChart = service.getTransactionsChart(month, year, "daily", null, null, null, principal);
        assertNotNull(dailyChart);
        assertEquals(31, dailyChart.size());
        assertEquals("01 Okt", dailyChart.get(0).getLabel());
        assertEquals(new BigDecimal("1000.00"), dailyChart.get(0).getIncome());
        assertEquals("02 Okt", dailyChart.get(1).getLabel());
        assertEquals(new BigDecimal("200.00"), dailyChart.get(1).getExpense());

        // Weekly
        List<TransactionChartResponse> weeklyChart = service.getTransactionsChart(month, year, "weekly", null, null, null, principal);
        assertNotNull(weeklyChart);
        assertEquals(5, weeklyChart.size());
        assertEquals("Minggu 1", weeklyChart.get(0).getLabel());
        assertEquals(new BigDecimal("1000.00"), weeklyChart.get(0).getIncome());
        assertEquals(new BigDecimal("200.00"), weeklyChart.get(0).getExpense());
        assertEquals("Minggu 2", weeklyChart.get(1).getLabel());
        assertEquals(new BigDecimal("500.00"), weeklyChart.get(1).getExpense());

        // Monthly (3 months back)
        List<TransactionChartResponse> monthlyChart = service.getTransactionsChart(month, year, "monthly", 3, null, null, principal);
        assertNotNull(monthlyChart);
        assertEquals(3, monthlyChart.size());
        assertEquals("Agu 2026", monthlyChart.get(0).getLabel());
        assertEquals("Sep 2026", monthlyChart.get(1).getLabel());
        assertEquals("Okt 2026", monthlyChart.get(2).getLabel());
        assertEquals(new BigDecimal("1000.00"), monthlyChart.get(2).getIncome());
        assertEquals(new BigDecimal("700.00"), monthlyChart.get(2).getExpense());

        // Filter by Category
        List<TransactionChartResponse> filteredChart = service.getTransactionsChart(month, year, "daily", null, List.of(cat.getId()), null, principal);
        assertNotNull(filteredChart);
        assertEquals(31, filteredChart.size());
        assertEquals(new BigDecimal("1000.00"), filteredChart.get(0).getIncome());

        // Non-existent category
        List<TransactionChartResponse> emptyCatChart = service.getTransactionsChart(month, year, "daily", null, List.of(999999), null, principal);
        assertEquals(31, emptyCatChart.size());
        assertEquals(BigDecimal.ZERO, emptyCatChart.get(0).getIncome());
    }

    @Test
    void testGetReportBiggestTransactionsLimitedToFiveAndCategoriesRetainedForBudget() {
        int year = 2026;
        int month = 11;

        // Create 7 categories
        TransactionCategory cat1 = categoryRepository.save(TransactionCategory.builder().name("Cat 1").budget(new BigDecimal("1000.00")).user(testUser).build());
        TransactionCategory cat2 = categoryRepository.save(TransactionCategory.builder().name("Cat 2").budget(new BigDecimal("1000.00")).user(testUser).build());
        TransactionCategory cat3 = categoryRepository.save(TransactionCategory.builder().name("Cat 3").budget(new BigDecimal("1000.00")).user(testUser).build());
        TransactionCategory cat4 = categoryRepository.save(TransactionCategory.builder().name("Cat 4").budget(new BigDecimal("1000.00")).user(testUser).build());
        TransactionCategory cat5 = categoryRepository.save(TransactionCategory.builder().name("Cat 5").budget(new BigDecimal("1000.00")).user(testUser).build());
        TransactionCategory cat6 = categoryRepository.save(TransactionCategory.builder().name("Cat 6").budget(new BigDecimal("1000.00")).user(testUser).build());
        TransactionCategory cat7 = categoryRepository.save(TransactionCategory.builder().name("Cat 7").budget(new BigDecimal("1000.00")).user(testUser).build());

        // Create 7 transactions with distinct amounts: Cat 7 has 700, Cat 6 has 600, etc.
        transactionRepository.save(Transaction.builder().description("Tx 1").amount(new BigDecimal("100.00")).type(TransactionType.EXPENSE).date(LocalDate.of(year, month, 1)).category(cat1).user(testUser).build());
        transactionRepository.save(Transaction.builder().description("Tx 2").amount(new BigDecimal("200.00")).type(TransactionType.EXPENSE).date(LocalDate.of(year, month, 2)).category(cat2).user(testUser).build());
        transactionRepository.save(Transaction.builder().description("Tx 3").amount(new BigDecimal("300.00")).type(TransactionType.EXPENSE).date(LocalDate.of(year, month, 3)).category(cat3).user(testUser).build());
        transactionRepository.save(Transaction.builder().description("Tx 4").amount(new BigDecimal("400.00")).type(TransactionType.EXPENSE).date(LocalDate.of(year, month, 4)).category(cat4).user(testUser).build());
        transactionRepository.save(Transaction.builder().description("Tx 5").amount(new BigDecimal("500.00")).type(TransactionType.EXPENSE).date(LocalDate.of(year, month, 5)).category(cat5).user(testUser).build());
        transactionRepository.save(Transaction.builder().description("Tx 6").amount(new BigDecimal("600.00")).type(TransactionType.EXPENSE).date(LocalDate.of(year, month, 6)).category(cat6).user(testUser).build());
        transactionRepository.save(Transaction.builder().description("Tx 7").amount(new BigDecimal("700.00")).type(TransactionType.EXPENSE).date(LocalDate.of(year, month, 7)).category(cat7).user(testUser).build());

        TransactionReportResponse response = service.get(month, year, principal);

        // Biggest transactions should be limited to 5
        assertNotNull(response.getBiggestTransactions());
        assertEquals(5, response.getBiggestTransactions().size());
        assertEquals(5, response.getBiggestTransaction().size());
        assertEquals("700.00", response.getBiggestTransactions().get(0).getAmount());
        assertEquals("600.00", response.getBiggestTransactions().get(1).getAmount());
        assertEquals("500.00", response.getBiggestTransactions().get(2).getAmount());
        assertEquals("400.00", response.getBiggestTransactions().get(3).getAmount());
        assertEquals("300.00", response.getBiggestTransactions().get(4).getAmount());

        // Categories used for budget report should retain all categories as before
        assertNotNull(response.getCategories());
        assertEquals(7, response.getCategories().size());
        assertTrue(response.getCategories().stream().noneMatch(c -> "Others".equals(c.getName())));
    }

    @Test
    void testGetCategoriesChartLimitedToFiveWithOthers() {
        // Create 7 categories
        TransactionCategory cat1 = categoryRepository.save(TransactionCategory.builder().name("Cat 1").user(testUser).build());
        TransactionCategory cat2 = categoryRepository.save(TransactionCategory.builder().name("Cat 2").user(testUser).build());
        TransactionCategory cat3 = categoryRepository.save(TransactionCategory.builder().name("Cat 3").user(testUser).build());
        TransactionCategory cat4 = categoryRepository.save(TransactionCategory.builder().name("Cat 4").user(testUser).build());
        TransactionCategory cat5 = categoryRepository.save(TransactionCategory.builder().name("Cat 5").user(testUser).build());
        TransactionCategory cat6 = categoryRepository.save(TransactionCategory.builder().name("Cat 6").user(testUser).build());
        TransactionCategory cat7 = categoryRepository.save(TransactionCategory.builder().name("Cat 7").user(testUser).build());

        // Transactions with expenses: Cat 7 has 700, Cat 6 has 600, etc.
        transactionRepository.save(Transaction.builder().description("Tx 1").amount(new BigDecimal("100.00")).type(TransactionType.EXPENSE).date(LocalDate.of(2026, 11, 1)).category(cat1).user(testUser).build());
        transactionRepository.save(Transaction.builder().description("Tx 2").amount(new BigDecimal("200.00")).type(TransactionType.EXPENSE).date(LocalDate.of(2026, 11, 2)).category(cat2).user(testUser).build());
        transactionRepository.save(Transaction.builder().description("Tx 3").amount(new BigDecimal("300.00")).type(TransactionType.EXPENSE).date(LocalDate.of(2026, 11, 3)).category(cat3).user(testUser).build());
        transactionRepository.save(Transaction.builder().description("Tx 4").amount(new BigDecimal("400.00")).type(TransactionType.EXPENSE).date(LocalDate.of(2026, 11, 4)).category(cat4).user(testUser).build());
        transactionRepository.save(Transaction.builder().description("Tx 5").amount(new BigDecimal("500.00")).type(TransactionType.EXPENSE).date(LocalDate.of(2026, 11, 5)).category(cat5).user(testUser).build());
        transactionRepository.save(Transaction.builder().description("Tx 6").amount(new BigDecimal("600.00")).type(TransactionType.EXPENSE).date(LocalDate.of(2026, 11, 6)).category(cat6).user(testUser).build());
        transactionRepository.save(Transaction.builder().description("Tx 7").amount(new BigDecimal("700.00")).type(TransactionType.EXPENSE).date(LocalDate.of(2026, 11, 7)).category(cat7).user(testUser).build());

        List<TransactionCount> chart = service.getCategoriesChart("", principal);

        assertNotNull(chart);
        assertEquals(5, chart.size());

        assertEquals("Cat 7", chart.get(0).getDescription());
        assertEquals(new BigDecimal("700.00"), chart.get(0).getExpense());

        assertEquals("Cat 6", chart.get(1).getDescription());
        assertEquals(new BigDecimal("600.00"), chart.get(1).getExpense());

        assertEquals("Cat 5", chart.get(2).getDescription());
        assertEquals(new BigDecimal("500.00"), chart.get(2).getExpense());

        assertEquals("Cat 4", chart.get(3).getDescription());
        assertEquals(new BigDecimal("400.00"), chart.get(3).getExpense());

        // Others: Cat 3 (300) + Cat 2 (200) + Cat 1 (100) = 600.00
        assertEquals("Others", chart.get(4).getDescription());
        assertEquals(new BigDecimal("600.00"), chart.get(4).getExpense());
    }

    @Test
    void testGetCategoriesChartFiveOrFewerDoesNotIncludeOthers() {
        TransactionCategory cat1 = categoryRepository.save(TransactionCategory.builder().name("Cat A").user(testUser).build());
        TransactionCategory cat2 = categoryRepository.save(TransactionCategory.builder().name("Cat B").user(testUser).build());
        TransactionCategory cat3 = categoryRepository.save(TransactionCategory.builder().name("Cat C").user(testUser).build());

        transactionRepository.save(Transaction.builder().description("Tx A").amount(new BigDecimal("100.00")).type(TransactionType.EXPENSE).date(LocalDate.of(2026, 11, 1)).category(cat1).user(testUser).build());
        transactionRepository.save(Transaction.builder().description("Tx B").amount(new BigDecimal("200.00")).type(TransactionType.EXPENSE).date(LocalDate.of(2026, 11, 2)).category(cat2).user(testUser).build());
        transactionRepository.save(Transaction.builder().description("Tx C").amount(new BigDecimal("300.00")).type(TransactionType.EXPENSE).date(LocalDate.of(2026, 11, 3)).category(cat3).user(testUser).build());

        List<TransactionCount> chart = service.getCategoriesChart("", principal);

        assertNotNull(chart);
        assertEquals(3, chart.size());
        assertEquals("Cat C", chart.get(0).getDescription());
        assertEquals("Cat B", chart.get(1).getDescription());
        assertEquals("Cat A", chart.get(2).getDescription());
        assertTrue(chart.stream().noneMatch(c -> "Others".equals(c.getDescription())));
    }
}
