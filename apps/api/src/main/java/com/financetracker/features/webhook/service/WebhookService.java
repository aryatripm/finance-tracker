package com.financetracker.features.webhook.service;

import com.financetracker.features.transaction.model.Transaction;
import com.financetracker.features.transaction.model.TransactionCategory;
import com.financetracker.features.transaction.model.TransactionType;
import com.financetracker.features.transaction.parser.bca.BcaEmailParser;
import com.financetracker.features.transaction.parser.model.ParsedTransaction;
import com.financetracker.features.transaction.repository.TransactionRepository;
import com.financetracker.features.transaction.service.TransactionCategoryMatchingService;
import com.financetracker.features.transaction.service.TransactionIntegrationLogService;
import com.financetracker.features.transaction.service.TransactionIntegrationService;
import com.financetracker.features.user.model.User;
import com.financetracker.features.user.repository.UserRepository;
import com.financetracker.features.webhook.model.EmailContent;
import com.financetracker.features.webhook.model.EmailForwardRequest;
import com.financetracker.features.webhook.model.WebhookResponse;
import com.financetracker.util.ValidationService;
import jakarta.mail.Multipart;
import jakarta.mail.Part;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.math.BigDecimal;
import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.time.Duration;
import java.time.LocalDate;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@RequiredArgsConstructor
public class WebhookService {

    private static final String GMAIL_INTEGRATION_NAME = "GMAIL-INTEGRATION";
    private static final String GMAIL_DISPLAY_NAME = "Gmail Auto-Forwarding";
    private static final String BCA_INTEGRATION_NAME = "BCA-EMAIL";
    private static final String BCA_DISPLAY_NAME = "BCA Email Sync";
    private static final String CHANNEL_EMAIL_FORWARD = "EMAIL_FORWARD";

    private final TransactionIntegrationLogService transactionIntegrationLogService;
    private final TransactionIntegrationService transactionIntegrationService;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final BcaEmailParser bcaEmailParser;
    private final TransactionCategoryMatchingService transactionCategoryMatchingService;
    private final ValidationService validationService;

    public WebhookResponse handleEmailForward(EmailForwardRequest payload, Principal principal) {
        validationService.validate(payload);

        var user = userRepository.findByUsername(principal.getName()).orElseThrow(
                () -> new ResponseStatusException(NOT_FOUND, "User not found")
        );

        EmailContent emailData;
        try {
            emailData = parseRawEmail(payload.getRawContent());
        } catch (Exception e) {
            transactionIntegrationLogService.recordLog(
                    user,
                    "Unknown",
                    "Failed to parse forwarded MIME email: " + e.getMessage(),
                    "FAILED",
                    "EMAIL-FORWARD",
                    "EMAIL_FORWARD",
                    null
            );
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed to parse forwarded email content");
        }

        String rawSender = emailData.getSender() != null ? emailData.getSender() : "";
        String senderLower = rawSender.toLowerCase();
        String subject = emailData.getSubject() != null ? emailData.getSubject() : "(No Subject)";

        if (senderLower.contains("forwarding-noreply@google.com")) {
            return handleGmailForwardingVerification(user, rawSender, subject, emailData);
        }

        if (senderLower.contains("bca")) {
            return handleBcaNotificationEmail(user, rawSender, subject, emailData);
        }

        String senderDisplay = rawSender.isBlank() ? "Unknown sender" : rawSender;
        transactionIntegrationLogService.recordLog(
                user,
                senderDisplay,
                "Unsupported email sender.\nSubject: " + subject + "\nCurrently only Gmail forwarding verification and BCA notification emails are supported.",
                "FAILED",
                "UNSUPPORTED-EMAIL",
                "EMAIL_FORWARD",
                null
        );
        throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Unsupported email sender. Currently only Gmail forwarding verification and BCA notification emails are supported."
        );
    }

    private WebhookResponse handleGmailForwardingVerification(User user, String sender, String subject, EmailContent emailData) {
        if (transactionIntegrationService.isIntegrationPaused(user, GMAIL_INTEGRATION_NAME)) {
            transactionIntegrationLogService.recordLog(
                    user,
                    sender,
                    "Skipped Gmail forwarding verification while integration is paused.\nSubject: " + subject,
                    "SKIPPED",
                    GMAIL_INTEGRATION_NAME,
                    "GMAIL_VERIFICATION",
                    null
            );
            return WebhookResponse.builder()
                    .status("SKIPPED")
                    .message("Gmail auto-forwarding integration is paused.")
                    .build();
        }

        String textToParse = emailData.getPlainText() != null ? emailData.getPlainText() : emailData.getHtmlText();
        String verificationLink = extractGoogleVerificationLink(textToParse);

        if (verificationLink == null) {
            transactionIntegrationService.upsertIntegration(
                    user,
                    GMAIL_INTEGRATION_NAME,
                    CHANNEL_EMAIL_FORWARD,
                    GMAIL_DISPLAY_NAME,
                    "FAILED",
                    null,
                    "Google forwarding verification link was not found in the email.",
                    false
            );
            transactionIntegrationLogService.recordLog(
                    user,
                    sender,
                    "Google forwarding verification link was not found in the email.\nSubject: " + subject,
                    "FAILED",
                    GMAIL_INTEGRATION_NAME,
                    "GMAIL_VERIFICATION",
                    null
            );
            return WebhookResponse.builder()
                    .status("FAILED")
                    .message("Google forwarding verification link was not found in the email.")
                    .build();
        }

        try {
            boolean confirmed = attemptAutomaticGoogleVerification(verificationLink);
            if (confirmed) {
                transactionIntegrationService.upsertIntegration(
                        user,
                        GMAIL_INTEGRATION_NAME,
                        CHANNEL_EMAIL_FORWARD,
                        GMAIL_DISPLAY_NAME,
                        "ACTIVE",
                        null,
                        null,
                        false
                );
                transactionIntegrationLogService.recordLog(
                        user,
                        sender,
                        "Gmail forwarding verified automatically.\nSubject: " + subject,
                        "SUCCESS",
                        GMAIL_INTEGRATION_NAME,
                        "GMAIL_VERIFICATION",
                        null
                );
                return WebhookResponse.builder()
                        .status("SUCCESS")
                        .message("Successfully verified Google forwarding link.")
                        .build();
            }

            transactionIntegrationService.upsertIntegration(
                    user,
                    GMAIL_INTEGRATION_NAME,
                    CHANNEL_EMAIL_FORWARD,
                    GMAIL_DISPLAY_NAME,
                    "MANUAL-VERIFYING",
                    verificationLink,
                    "Automatic verification requires manual confirmation in your browser.",
                    false
            );
            transactionIntegrationLogService.recordLog(
                    user,
                    sender,
                    "Captured Google forwarding link; manual confirmation required.\nLink: " + verificationLink,
                    "SUCCESS",
                    GMAIL_INTEGRATION_NAME,
                    "GMAIL_VERIFICATION",
                    null
            );
            return WebhookResponse.builder()
                    .status("MANUAL_VERIFYING")
                    .message("Verification link captured; open the link in Integrations to finish confirmation.")
                    .build();
        } catch (Exception ex) {
            transactionIntegrationService.upsertIntegration(
                    user,
                    GMAIL_INTEGRATION_NAME,
                    CHANNEL_EMAIL_FORWARD,
                    GMAIL_DISPLAY_NAME,
                    "MANUAL-VERIFYING",
                    verificationLink,
                    "Auto-verification could not complete: " + ex.getMessage(),
                    false
            );
            transactionIntegrationLogService.recordLog(
                    user,
                    sender,
                    "Automatic Google forwarding verification failed (" + ex.getMessage() + "). Open link manually: " + verificationLink,
                    "FAILED",
                    GMAIL_INTEGRATION_NAME,
                    "GMAIL_VERIFICATION",
                    null
            );
            return WebhookResponse.builder()
                    .status("MANUAL_VERIFYING")
                    .message("Captured Google forwarding link for manual verification.")
                    .build();
        }
    }

    private WebhookResponse handleBcaNotificationEmail(User user, String sender, String subject, EmailContent emailData) {
        if (transactionIntegrationService.isIntegrationPaused(user, BCA_INTEGRATION_NAME)
                || transactionIntegrationService.isIntegrationPaused(user, GMAIL_INTEGRATION_NAME)) {
            transactionIntegrationLogService.recordLog(
                    user,
                    sender,
                    "Skipped BCA notification email while integration is paused.\nSubject: " + subject,
                    "SKIPPED",
                    BCA_INTEGRATION_NAME,
                    "BCA_EMAIL",
                    null
            );
            return WebhookResponse.builder()
                    .status("SKIPPED")
                    .message("BCA email integration is currently paused.")
                    .build();
        }

        String textToParse = emailData.getHtmlText() != null ? emailData.getHtmlText() : emailData.getPlainText();
        if (textToParse == null || textToParse.isBlank()) {
            transactionIntegrationLogService.recordLog(
                    user,
                    sender,
                    "Failed parsing BCA email: empty email body.\nSubject: " + subject,
                    "FAILED",
                    BCA_INTEGRATION_NAME,
                    "BCA_EMAIL",
                    null
            );
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed parsing BCA email: empty email body");
        }

        try {
            ParsedTransaction parsedTx = bcaEmailParser.parse(textToParse);
            TransactionCategory category = transactionCategoryMatchingService
                    .findMatchingCategory(user, parsedTx.getDescription())
                    .orElse(null);

            Transaction tx = Transaction.builder()
                    .amount(new BigDecimal(parsedTx.getAmount()))
                    .description(parsedTx.getDescription())
                    .date(LocalDate.parse(parsedTx.getDate()))
                    .type(TransactionType.valueOf(parsedTx.getType()))
                    .category(category)
                    .user(user)
                    .build();

            Transaction savedTx = transactionRepository.save(tx);
            transactionIntegrationService.upsertIntegration(
                    user,
                    BCA_INTEGRATION_NAME,
                    CHANNEL_EMAIL_FORWARD,
                    BCA_DISPLAY_NAME,
                    "ACTIVE",
                    null,
                    null,
                    true
            );

            String logMessage = "Recorded transaction: " + parsedTx.getDescription()
                    + " (" + parsedTx.getAmount() + ")"
                    + (category != null ? " [Category: " + category.getName() + "]" : "")
                    + "\nSubject: " + subject;
            transactionIntegrationLogService.recordLog(
                    user,
                    sender,
                    logMessage,
                    "SUCCESS",
                    BCA_INTEGRATION_NAME,
                    "BCA_EMAIL",
                    savedTx.getId()
            );

            return WebhookResponse.builder()
                    .status("SUCCESS")
                    .message("Successfully parsed and saved BCA transaction")
                    .build();
        } catch (Exception e) {
            transactionIntegrationLogService.recordLog(
                    user,
                    sender,
                    "Failed parsing BCA email (" + subject + "): " + e.getMessage(),
                    "FAILED",
                    BCA_INTEGRATION_NAME,
                    "BCA_EMAIL",
                    null
            );
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed parsing BCA email: " + e.getMessage());
        }
    }

    private String extractGoogleVerificationLink(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        String normalized = text.replace("&amp;", "&");
        Pattern pattern = Pattern.compile("https://(mail-settings|mail)\\.google\\.com/mail/\\S+");
        Matcher matcher = pattern.matcher(normalized);
        if (!matcher.find()) {
            return null;
        }
        String candidate = matcher.group();
        return candidate.replaceAll("[.,;)>\\]\"']+$", "");
    }

    private boolean attemptAutomaticGoogleVerification(String verificationLink) throws Exception {
        CookieManager cookieManager = new CookieManager();
        HttpClient client = HttpClient.newBuilder()
                .cookieHandler(cookieManager)
                .followRedirects(HttpClient.Redirect.ALWAYS)
                .connectTimeout(Duration.ofSeconds(10))
                .build();

        HttpRequest getReq = HttpRequest.newBuilder()
                .uri(URI.create(verificationLink))
                .timeout(Duration.ofSeconds(10))
                .GET()
                .build();

        HttpResponse<String> getRes = client.send(getReq, HttpResponse.BodyHandlers.ofString());
        if (getRes.statusCode() >= 400 || (getRes.uri() != null && getRes.uri().getHost() != null
                && getRes.uri().getHost().contains("accounts.google.com"))) {
            return false;
        }

        String html = getRes.body() != null ? getRes.body() : "";
        String actionUrl = "";
        Matcher actionMatcher = Pattern.compile("<form[^>]+action=[\"']([^\"']+)[\"']", Pattern.CASE_INSENSITIVE).matcher(html);
        if (actionMatcher.find()) {
            actionUrl = actionMatcher.group(1).replace("&amp;", "&");
            if (actionUrl.startsWith("/")) {
                URI baseUri = getRes.uri();
                actionUrl = baseUri.getScheme() + "://" + baseUri.getHost() + actionUrl;
            }
        }

        if (actionUrl.isEmpty()) {
            return false;
        }

        StringBuilder formData = new StringBuilder();
        appendFormInputs(html, "<input[^>]+type=[\"']hidden[\"'][^>]*>", formData);
        appendFormInputs(html, "<input[^>]+type=[\"']submit[\"'][^>]*>", formData);

        HttpRequest postReq = HttpRequest.newBuilder()
                .uri(URI.create(actionUrl))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(formData.toString()))
                .build();
        HttpResponse<String> postRes = client.send(postReq, HttpResponse.BodyHandlers.ofString());

        boolean redirectedToLogin = postRes.uri() != null && postRes.uri().getHost() != null
                && postRes.uri().getHost().contains("accounts.google.com");
        return postRes.statusCode() >= 200 && postRes.statusCode() < 400 && !redirectedToLogin;
    }

    private void appendFormInputs(String html, String inputRegex, StringBuilder formData) {
        Matcher inputMatcher = Pattern.compile(inputRegex, Pattern.CASE_INSENSITIVE).matcher(html);
        while (inputMatcher.find()) {
            String inputHtml = inputMatcher.group(0);
            Matcher nameMatcher = Pattern.compile("name=[\"']([^\"']+)[\"']", Pattern.CASE_INSENSITIVE).matcher(inputHtml);
            Matcher valueMatcher = Pattern.compile("value=[\"']([^\"']*)[\"']", Pattern.CASE_INSENSITIVE).matcher(inputHtml);
            if (nameMatcher.find() && valueMatcher.find()) {
                if (formData.length() > 0) {
                    formData.append("&");
                }
                formData.append(URLEncoder.encode(nameMatcher.group(1), StandardCharsets.UTF_8))
                        .append("=")
                        .append(URLEncoder.encode(valueMatcher.group(1), StandardCharsets.UTF_8));
            }
        }
    }

    private EmailContent parseRawEmail(String rawContent) throws Exception {
        InputStream is = new ByteArrayInputStream(rawContent.getBytes(StandardCharsets.UTF_8));
        Session session = Session.getDefaultInstance(new Properties());
        MimeMessage message = new MimeMessage(session, is);

        EmailContent content = new EmailContent();

        if (message.getFrom() != null && message.getFrom().length > 0) {
            content.setSender(message.getFrom()[0].toString());
        }
        content.setSubject(message.getSubject());
        extractBody(message, content);

        return content;
    }

    private void extractBody(Part part, EmailContent content) throws Exception {
        if (part.isMimeType("text/plain")) {
            content.setPlainText((String) part.getContent());
        } else if (part.isMimeType("text/html")) {
            content.setHtmlText((String) part.getContent());
        } else if (part.isMimeType("multipart/*")) {
            Multipart multipart = (Multipart) part.getContent();
            for (int i = 0; i < multipart.getCount(); i++) {
                extractBody(multipart.getBodyPart(i), content);
            }
        }
    }
}
