package com.financetracker.features.webhook.service;

import com.financetracker.features.transaction.model.Transaction;
import com.financetracker.features.transaction.parser.bca.BcaEmailParser;
import com.financetracker.features.transaction.parser.model.ParsedTransaction;
import com.financetracker.features.transaction.repository.TransactionRepository;
import com.financetracker.features.transaction.service.TransactionCategoryMatchingService;
import com.financetracker.features.transaction.service.TransactionIntegrationLogService;
import com.financetracker.features.transaction.service.TransactionIntegrationService;
import com.financetracker.features.user.model.User;
import com.financetracker.features.user.repository.UserRepository;
import com.financetracker.features.webhook.model.EmailForwardRequest;
import com.financetracker.features.webhook.model.WebhookResponse;
import com.financetracker.util.ValidationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.security.Principal;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WebhookServiceUnitTest {

    @Mock
    private TransactionIntegrationLogService logService;

    @Mock
    private TransactionIntegrationService integrationService;

    @Mock
    private UserRepository userRepository;

    @Mock
    private TransactionRepository transactionRepository;

    @Mock
    private BcaEmailParser bcaEmailParser;

    @Mock
    private TransactionCategoryMatchingService categoryMatchingService;

    @Mock
    private ValidationService validationService;

    @InjectMocks
    private WebhookService webhookService;

    private User testUser;
    private Principal principal;

    @BeforeEach
    void setUp() {
        testUser = User.builder()
                .id(UUID.randomUUID())
                .username("unit_user")
                .email("unit@example.com")
                .build();
        principal = () -> "unit_user";
    }

    @Test
    void handleEmailForward_unsupportedSender_logsSingleFailedEntryAndThrowsBadRequest() {
        when(userRepository.findByUsername("unit_user")).thenReturn(Optional.of(testUser));

        String rawEmail = "From: receipts@gojek.com\n" +
                "Subject: GoRide Receipt\n" +
                "MIME-Version: 1.0\n" +
                "Content-Type: text/plain; charset=UTF-8\n\n" +
                "Trip total Rp 20.000";

        ResponseStatusException ex = assertThrows(ResponseStatusException.class, () ->
                webhookService.handleEmailForward(new EmailForwardRequest(rawEmail), principal)
        );

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verify(logService, times(1)).recordLog(
                eq(testUser),
                contains("gojek.com"),
                contains("Unsupported email sender"),
                eq("FAILED"),
                eq("UNSUPPORTED-EMAIL"),
                eq("EMAIL_FORWARD"),
                isNull()
        );
        verify(logService, never()).recordLog(any(), any(), any(), eq("SUCCESS"), any(), any(), any());
    }

    @Test
    void handleEmailForward_bcaSuccess_recordsOneLogAndUpsertsIntegration() throws Exception {
        when(userRepository.findByUsername("unit_user")).thenReturn(Optional.of(testUser));
        when(integrationService.isIntegrationPaused(testUser, "BCA-EMAIL")).thenReturn(false);
        when(integrationService.isIntegrationPaused(testUser, "GMAIL-INTEGRATION")).thenReturn(false);

        when(bcaEmailParser.parse(anyString())).thenReturn(ParsedTransaction.builder()
                .amount("35000")
                .description("KOPI KENANGAN")
                .date("2026-12-05")
                .type("EXPENSE")
                .build());
        when(categoryMatchingService.findMatchingCategory(testUser, "KOPI KENANGAN")).thenReturn(Optional.empty());
        when(transactionRepository.save(any(Transaction.class))).thenAnswer(inv -> {
            Transaction tx = inv.getArgument(0);
            tx.setId(99);
            return tx;
        });

        String rawEmail = "From: BCA <informasi@bca.co.id>\n" +
                "Subject: Transaksi Berhasil\n" +
                "MIME-Version: 1.0\n" +
                "Content-Type: text/html; charset=UTF-8\n\n" +
                "<html><body>Berhasil</body></html>";

        WebhookResponse resp = webhookService.handleEmailForward(new EmailForwardRequest(rawEmail), principal);
        assertEquals("SUCCESS", resp.getStatus());

        verify(integrationService).upsertIntegration(
                eq(testUser),
                eq("BCA-EMAIL"),
                eq("EMAIL_FORWARD"),
                eq("BCA Email Sync"),
                eq("ACTIVE"),
                isNull(),
                isNull(),
                eq(true)
        );
        verify(logService, times(1)).recordLog(
                eq(testUser),
                contains("bca.co.id"),
                contains("KOPI KENANGAN"),
                eq("SUCCESS"),
                eq("BCA-EMAIL"),
                eq("BCA_EMAIL"),
                eq(99)
        );
    }

    @Test
    void handleEmailForward_gmailPaused_skipsAndRecordsSkippedLog() {
        when(userRepository.findByUsername("unit_user")).thenReturn(Optional.of(testUser));
        when(integrationService.isIntegrationPaused(testUser, "GMAIL-INTEGRATION")).thenReturn(true);

        String rawEmail = "From: forwarding-noreply@google.com\n" +
                "Subject: Gmail Forwarding Confirmation\n" +
                "MIME-Version: 1.0\n" +
                "Content-Type: text/plain; charset=UTF-8\n\n" +
                "https://mail-settings.google.com/mail/vf-123";

        WebhookResponse resp = webhookService.handleEmailForward(new EmailForwardRequest(rawEmail), principal);
        assertEquals("SKIPPED", resp.getStatus());
        verify(logService, times(1)).recordLog(
                eq(testUser),
                contains("forwarding-noreply@google.com"),
                anyString(),
                eq("SKIPPED"),
                eq("GMAIL-INTEGRATION"),
                eq("GMAIL_VERIFICATION"),
                isNull()
        );
    }
}
