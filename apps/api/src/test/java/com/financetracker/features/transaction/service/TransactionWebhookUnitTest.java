package com.financetracker.features.transaction.service;

import com.financetracker.features.transaction.model.Transaction;
import com.financetracker.features.transaction.model.TransactionType;
import com.financetracker.features.transaction.parser.BankStatementParserService;
import com.financetracker.features.transaction.repository.RecurringTransactionRepository;
import com.financetracker.features.transaction.repository.TransactionCategoryRepository;
import com.financetracker.features.transaction.repository.TransactionRepository;
import com.financetracker.features.user.model.User;
import com.financetracker.features.user.repository.UserRepository;
import com.financetracker.features.webhook.model.CreateTransactionWebhookRequest;
import com.financetracker.features.webhook.model.WebhookResponse;
import com.financetracker.util.QueryHelper;
import com.financetracker.util.ValidationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.security.Principal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransactionWebhookUnitTest {

    @Mock
    private ValidationService validationService;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private TransactionCategoryRepository transactionCategoryRepository;

    @Mock
    private RecurringTransactionRepository recurringTransactionRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private QueryHelper<Transaction> queryHelper;

    @Mock
    private BankStatementParserService bankStatementParserService;

    @Mock
    private TransactionCategoryMatchingService categoryMatchingService;

    @Mock
    private TransactionIntegrationService integrationService;

    @Mock
    private TransactionIntegrationLogService logService;

    @InjectMocks
    private TransactionService transactionService;

    private User testUser;
    private Principal principal;

    @BeforeEach
    void setUp() {
        testUser = User.builder().id(UUID.randomUUID()).username("webhook_tester").email("wt@example.com").build();
        principal = () -> "webhook_tester";
    }

    @Test
    void createTransactionFromEmail_validIncomePayload_savesTransactionLogAndIntegration() {
        when(userRepository.findByUsername("webhook_tester")).thenReturn(Optional.of(testUser));
        when(integrationService.isIntegrationPaused(testUser, "WEBHOOK-SHORTCUT")).thenReturn(false);
        when(categoryMatchingService.findMatchingCategory(testUser, "Freelance")).thenReturn(Optional.empty());
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(inv -> {
            Transaction tx = inv.getArgument(0);
            tx.setId(55);
            assertEquals(TransactionType.INCOME, tx.getType());
            assertEquals(new BigDecimal("250000"), tx.getAmount());
            return tx;
        });

        WebhookResponse resp = transactionService.createTransactionFromEmail(
                CreateTransactionWebhookRequest.builder()
                        .date("2026-12-05")
                        .description("Freelance")
                        .amount("250000")
                        .type("INCOME")
                        .source("iOS Shortcut")
                        .build(),
                principal
        );

        assertEquals("Transaction created successfully", resp.getStatus());
        verify(integrationService).upsertIntegration(
                eq(testUser),
                eq("WEBHOOK-SHORTCUT"),
                eq("WEBHOOK_SHORTCUT"),
                eq("iOS Shortcut & Webhook"),
                eq("ACTIVE"),
                isNull(),
                isNull(),
                eq(true)
        );
        verify(logService).recordLog(
                eq(testUser),
                eq("iOS Shortcut"),
                contains("INCOME"),
                eq("SUCCESS"),
                eq("WEBHOOK-SHORTCUT"),
                eq("WEBHOOK_SHORTCUT"),
                eq(55)
        );
    }

    @Test
    void createTransactionFromEmail_invalidAmount_recordsFailedLogAndReturnsBadRequest() {
        when(userRepository.findByUsername("webhook_tester")).thenReturn(Optional.of(testUser));
        when(integrationService.isIntegrationPaused(testUser, "WEBHOOK-SHORTCUT")).thenReturn(false);

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                transactionService.createTransactionFromEmail(
                        CreateTransactionWebhookRequest.builder()
                                .date("2026-12-05")
                                .description("Invalid")
                                .amount("-100")
                                .build(),
                        principal
                )
        );

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(logService).recordLog(
                eq(testUser),
                eq("Webhook / iOS Shortcut"),
                contains("Invalid webhook amount"),
                eq("FAILED"),
                eq("WEBHOOK-SHORTCUT"),
                eq("WEBHOOK_SHORTCUT"),
                isNull()
        );
    }
}
