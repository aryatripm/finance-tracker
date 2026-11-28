package com.financetracker.features.webhook.service;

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
import com.financetracker.features.webhook.model.EmailForwardRequest;
import com.financetracker.features.webhook.model.WebhookResponse;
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
class WebhookServiceTest extends BaseIntegrationTest {

    @Autowired
    private WebhookService webhookService;

    @Autowired
    private TransactionRepository transactionRepository;

    @Autowired
    private TransactionCategoryRepository categoryRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    private User testUser;
    private Principal principal;
    private TransactionCategory foodCategory;

    @BeforeEach
    void setUp() {
        Role role = roleRepository.save(Role.builder()
                .name("ROLE_USER_" + UUID.randomUUID())
                .build());

        testUser = userRepository.save(User.builder()
                .id(UUID.randomUUID())
                .username("webhook_user_" + UUID.randomUUID())
                .email("webhook_" + UUID.randomUUID() + "@example.com")
                .password("password")
                .roles(Set.of(role))
                .build());

        principal = new UsernamePasswordAuthenticationToken(testUser.getUsername(), null);

        foodCategory = categoryRepository.save(TransactionCategory.builder()
                .name("Food & Beverage")
                .user(testUser)
                .build());
    }

    private String buildBcaRawEmail(String merchantName) {
        return "From: BCA <informasi@bca.co.id>\n" +
                "Subject: Transaksi Berhasil\n" +
                "MIME-Version: 1.0\n" +
                "Content-Type: text/html; charset=UTF-8\n\n" +
                "<html><body><table>\n" +
                "<tr><td>Status</td><td>:</td><td>Berhasil</td></tr>\n" +
                "<tr><td>Merchant / ATM</td><td>:</td><td>" + merchantName + "</td></tr>\n" +
                "<tr><td>Type Transaksi</td><td>:</td><td>QRIS</td></tr>\n" +
                "<tr><td>Tanggal Transaksi</td><td>:</td><td>24/10/2026 10:15:00</td></tr>\n" +
                "<tr><td>Total Bayar</td><td>:</td><td>Rp 30.000,00</td></tr>\n" +
                "</table></body></html>";
    }

    @Test
    void handleEmailForward_autoSetsCategoryFromSimilarPreviousTransaction() {
        // User already has a previous categorized transaction "Kopi Kenangan"
        transactionRepository.save(Transaction.builder()
                .description("Kopi Kenangan")
                .amount(new BigDecimal("22000"))
                .date(LocalDate.now().minusDays(2))
                .type(TransactionType.EXPENSE)
                .category(foodCategory)
                .user(testUser)
                .build());

        // Forwarded email arrives with merchant "KOPI KENANGAN KEMANG"
        String rawEmail = buildBcaRawEmail("KOPI KENANGAN KEMANG");
        EmailForwardRequest request = EmailForwardRequest.builder()
                .rawContent(rawEmail)
                .build();

        WebhookResponse response = webhookService.handleEmailForward(request, principal);
        assertNotNull(response);
        assertEquals("SUCCESS", response.getStatus());

        // Verify the saved transaction
        List<Transaction> userTransactions = transactionRepository.findAll()
                .stream()
                .filter(t -> t.getUser().getId().equals(testUser.getId()) && t.getDescription().contains("KOPI KENANGAN KEMANG"))
                .toList();

        assertEquals(1, userTransactions.size());
        Transaction savedTx = userTransactions.get(0);
        assertNotNull(savedTx.getCategory(), "Category should be automatically matched and set");
        assertEquals(foodCategory.getId(), savedTx.getCategory().getId());
        assertEquals("Food & Beverage", savedTx.getCategory().getName());
    }

    @Test
    void handleEmailForward_noMatchingPreviousTransaction_categoryIsNull() {
        // Forwarded email arrives for a merchant user never visited
        String rawEmail = buildBcaRawEmail("UNKNOWN STORE XYZ");
        EmailForwardRequest request = EmailForwardRequest.builder()
                .rawContent(rawEmail)
                .build();

        WebhookResponse response = webhookService.handleEmailForward(request, principal);
        assertNotNull(response);
        assertEquals("SUCCESS", response.getStatus());

        List<Transaction> userTransactions = transactionRepository.findAll()
                .stream()
                .filter(t -> t.getUser().getId().equals(testUser.getId()) && t.getDescription().contains("UNKNOWN STORE XYZ"))
                .toList();

        assertEquals(1, userTransactions.size());
        Transaction savedTx = userTransactions.get(0);
        assertNull(savedTx.getCategory(), "Category should be null when no matching previous transaction exists");
    }
}
