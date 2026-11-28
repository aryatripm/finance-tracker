package com.financetracker.features.transaction.controller;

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
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@Transactional
class TransactionReportControllerTest extends BaseIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private TransactionCategoryRepository categoryRepository;

    @Autowired
    private TransactionRepository transactionRepository;

    private User testUser;
    private UsernamePasswordAuthenticationToken principal;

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
    void testGetReportEndpointReturnsNewFields() throws Exception {
        TransactionCategory cat = categoryRepository.save(TransactionCategory.builder()
                .name("Salary Cat")
                .icon("briefcase")
                .budget(new BigDecimal("1000.00"))
                .user(testUser)
                .build());

        Transaction transaction = Transaction.builder()
                .amount(new BigDecimal("1000.00"))
                .description("Salary")
                .date(LocalDate.of(2026, 10, 10))
                .type(TransactionType.INCOME)
                .category(cat)
                .user(testUser)
                .build();
        transactionRepository.save(transaction);

        mockMvc.perform(get("/api/v1/transactions/reports/")
                        .param("month", "10")
                        .param("year", "2026")
                        .with(SecurityMockMvcRequestPostProcessors.authentication(principal))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.month").value(10))
                .andExpect(jsonPath("$.data.year").value(2026))
                .andExpect(jsonPath("$.data.comparison.incomeGrowthPercentage").value(100.0))
                .andExpect(jsonPath("$.data.comparison.previousMonthIncome").value("0"))
                .andExpect(jsonPath("$.data.summaryCounts.totalTransactions").value(1))
                .andExpect(jsonPath("$.data.summaryCounts.incomeTransactions").value(1))
                .andExpect(jsonPath("$.data.summaryCounts.expenseTransactions").value(0))
                .andExpect(jsonPath("$.data.averages.dailyAverageIncome").value("32.26"))
                .andExpect(jsonPath("$.data.averages.dailyAverageExpense").value("0.00"))
                .andExpect(jsonPath("$.data.categories[0].allocationPercentage").value(100.0))
                .andExpect(jsonPath("$.data.categories[0].icon").value("briefcase"))
                .andExpect(jsonPath("$.data.biggestTransactions[0].description").value("Salary"))
                .andExpect(jsonPath("$.data.biggestTransactions[0].category.icon").value("briefcase"))
                .andExpect(jsonPath("$.data.dailyCashFlow[9].date").value("2026-10-10"))
                .andExpect(jsonPath("$.data.dailyCashFlow[9].income").value(1000.00))
                .andExpect(jsonPath("$.data.dailyCashFlow[9].net").value(1000.00));
    }

    @Test
    void testGetTransactionsChartEndpoint() throws Exception {
        Transaction transaction = Transaction.builder()
                .amount(new BigDecimal("5000000.00"))
                .description("Salary")
                .date(LocalDate.of(2026, 10, 1))
                .type(TransactionType.INCOME)
                .user(testUser)
                .build();
        transactionRepository.save(transaction);

        mockMvc.perform(get("/api/v1/transactions/reports/transactions")
                        .param("month", "10")
                        .param("year", "2026")
                        .param("groupBy", "daily")
                        .with(SecurityMockMvcRequestPostProcessors.authentication(principal))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].date").value("2026-10-01"))
                .andExpect(jsonPath("$.data[0].label").value("01 Okt"))
                .andExpect(jsonPath("$.data[0].income").value(5000000.00))
                .andExpect(jsonPath("$.data[0].net").value(5000000.00));

        mockMvc.perform(get("/api/v1/transactions/reports/transactions")
                        .param("month", "10")
                        .param("year", "2026")
                        .param("groupBy", "weekly")
                        .with(SecurityMockMvcRequestPostProcessors.authentication(principal))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].label").value("Minggu 1"))
                .andExpect(jsonPath("$.data[0].income").value(5000000.00));

        mockMvc.perform(get("/api/v1/transactions/reports/transactions")
                        .param("month", "10")
                        .param("year", "2026")
                        .param("groupBy", "monthly")
                        .param("monthsBack", "3")
                        .with(SecurityMockMvcRequestPostProcessors.authentication(principal))
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[2].label").value("Okt 2026"))
                .andExpect(jsonPath("$.data[2].income").value(5000000.00));
    }
}
