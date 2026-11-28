package com.financetracker.features.webhook.service;

import com.financetracker.features.transaction.model.Transaction;
import com.financetracker.features.transaction.model.TransactionCategory;
import com.financetracker.features.transaction.model.TransactionType;
import com.financetracker.features.transaction.repository.TransactionRepository;
import com.financetracker.features.transaction.parser.bca.BcaEmailParser;
import com.financetracker.features.transaction.parser.model.ParsedTransaction;
import com.financetracker.features.transaction.service.TransactionCategoryMatchingService;
import java.math.BigDecimal;
import java.time.LocalDate;
import com.financetracker.features.transaction.model.TransactionIntegration;
import com.financetracker.features.transaction.model.TransactionIntegrationLog;
import com.financetracker.features.transaction.repository.TransactionIntegrationLogRepository;
import com.financetracker.features.transaction.repository.TransactionIntegrationRepository;
import com.financetracker.features.user.model.User;
import com.financetracker.features.user.repository.UserRepository;
import com.financetracker.features.webhook.model.EmailContent;
import com.financetracker.features.webhook.model.EmailForwardRequest;
import com.financetracker.features.webhook.model.WebhookResponse;
import jakarta.mail.MessagingException;
import jakarta.mail.Multipart;
import jakarta.mail.Part;
import jakarta.mail.Session;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.rmi.server.ExportException;
import java.security.Principal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.springframework.http.HttpStatus.NOT_FOUND;

@Service
@RequiredArgsConstructor
public class WebhookService {

    private final TransactionIntegrationLogRepository transactionIntegrationLogRepository;
    private final TransactionIntegrationRepository transactionIntegrationRepository;
    private final UserRepository userRepository;
    private final TransactionRepository transactionRepository;
    private final BcaEmailParser bcaEmailParser;
    private final TransactionCategoryMatchingService transactionCategoryMatchingService;

    public WebhookResponse handleEmailForward(EmailForwardRequest payload, Principal principal) {

        var user = userRepository.findByUsername(principal.getName()).orElseThrow(
                () -> new ResponseStatusException(NOT_FOUND, "User not found")
        );

        try {
            EmailContent emailData = parseRawEmail(payload.getRawContent());
            insertTransactionIntegrationLog(user, emailData.getSender(), "Subject: " + emailData.getSubject() + "\nContent: " + emailData.getPlainText() + "\n" + emailData.getHtmlText(), "SUCCESS");

            String sender = emailData.getSender() != null ? emailData.getSender().toLowerCase() : "";

            if (sender.contains("forwarding-noreply@google.com")) {
                insertOrUpdateTransactionIntegration(user, "VERIFYING","GMAIL-INTEGRATION");

                String textToParse = emailData.getPlainText();
                if (textToParse == null) {
                    textToParse = emailData.getHtmlText();
                }

                if (textToParse != null) {
                    Pattern pattern = Pattern.compile("https://(mail-settings|mail)\\.google\\.com/mail/\\S+");
                    Matcher matcher = pattern.matcher(textToParse);

                    if (matcher.find()) {
                        String verificationLink = matcher.group();
                        insertTransactionIntegrationLog(user, sender, "Get link successfully : " + verificationLink, "SUCCESS");

                        try {
                            CookieManager cookieManager = new CookieManager();
                            HttpClient client = HttpClient.newBuilder()
                                    .cookieHandler(cookieManager)
                                    .followRedirects(HttpClient.Redirect.ALWAYS)
                                    .build();

                            HttpRequest getReq = HttpRequest.newBuilder()
                                    .uri(URI.create(verificationLink))
                                    .GET()
                                    .build();

                            HttpResponse<String> getRes = client.send(getReq, HttpResponse.BodyHandlers.ofString());
                            String html = getRes.body();
                            
                            // Parse form action
                            String actionUrl = "";
                            Matcher actionMatcher = Pattern.compile("<form[^>]+action=[\"']([^\"']+)[\"']", Pattern.CASE_INSENSITIVE).matcher(html);
                            if (actionMatcher.find()) {
                                actionUrl = actionMatcher.group(1).replace("&amp;", "&");
                                if (actionUrl.startsWith("/")) {
                                    URI baseUri = getRes.uri();
                                    actionUrl = baseUri.getScheme() + "://" + baseUri.getHost() + actionUrl;
                                }
                            }
                            
                            if (!actionUrl.isEmpty()) {
                                StringBuilder formData = new StringBuilder();
                                Matcher inputMatcher = Pattern.compile("<input[^>]+type=[\"']hidden[\"'][^>]*>", Pattern.CASE_INSENSITIVE).matcher(html);
                                while (inputMatcher.find()) {
                                    String inputHtml = inputMatcher.group(0);
                                    Matcher nameMatcher = Pattern.compile("name=[\"']([^\"']+)[\"']", Pattern.CASE_INSENSITIVE).matcher(inputHtml);
                                    Matcher valueMatcher = Pattern.compile("value=[\"']([^\"']*)[\"']", Pattern.CASE_INSENSITIVE).matcher(inputHtml);
                                    if (nameMatcher.find() && valueMatcher.find()) {
                                        if (formData.length() > 0) formData.append("&");
                                        formData.append(URLEncoder.encode(nameMatcher.group(1), StandardCharsets.UTF_8))
                                                .append("=")
                                                .append(URLEncoder.encode(valueMatcher.group(1), StandardCharsets.UTF_8));
                                    }
                                }
                                
                                Matcher submitMatcher = Pattern.compile("<input[^>]+type=[\"']submit[\"'][^>]*>", Pattern.CASE_INSENSITIVE).matcher(html);
                                if (submitMatcher.find()) {
                                    String submitHtml = submitMatcher.group(0);
                                    Matcher nameMatcher = Pattern.compile("name=[\"']([^\"']+)[\"']", Pattern.CASE_INSENSITIVE).matcher(submitHtml);
                                    Matcher valueMatcher = Pattern.compile("value=[\"']([^\"']*)[\"']", Pattern.CASE_INSENSITIVE).matcher(submitHtml);
                                    if (nameMatcher.find() && valueMatcher.find()) {
                                        if (formData.length() > 0) formData.append("&");
                                        formData.append(URLEncoder.encode(nameMatcher.group(1), StandardCharsets.UTF_8))
                                                .append("=")
                                                .append(URLEncoder.encode(valueMatcher.group(1), StandardCharsets.UTF_8));
                                    }
                                }
                                
                                HttpRequest postReq = HttpRequest.newBuilder()
                                        .uri(URI.create(actionUrl))
                                        .header("Content-Type", "application/x-www-form-urlencoded")
                                        .POST(HttpRequest.BodyPublishers.ofString(formData.toString()))
                                        .build();
                                HttpResponse<String> postRes = client.send(postReq, HttpResponse.BodyHandlers.ofString());
                                
                                insertOrUpdateTransactionIntegration(user, "SUCCESS","GMAIL-INTEGRATION");
                                insertTransactionIntegrationLog(user, emailData.getSender(), "Auto verification POST trigger response code: " + postRes.statusCode(), "SUCCESS");
                            } else {
                                insertOrUpdateTransactionIntegration(user, "SUCCESS","GMAIL-INTEGRATION");
                                insertTransactionIntegrationLog(user, emailData.getSender(), "Auto verification GET trigger response code: " + getRes.statusCode() + " (No form found, possibly verified)", "SUCCESS");
                            }

                        } catch (Exception ex) {
                            insertOrUpdateTransactionIntegration(user, "MANUAL-VERIFYING","GMAIL-INTEGRATION");
                            insertTransactionIntegrationLog(user, emailData.getSender(), "Gagal memanggil URL verifikasi secara otomatis: " + ex.getMessage(), "FAILED");
                        }

                        return WebhookResponse.builder()
                                .status("SUCCESS")
                                .message("Berhasil mendapatkan dan memverifikasi link Google Forwarding: " + verificationLink)
                                .build();
                    }
                }

                return WebhookResponse.builder()
                        .status("FAILED")
                        .message("Tidak ditemukan link verifikasi Google pada email.")
                        .build();

            }
            else if (sender.contains("bca")) {
                String textToParse = emailData.getHtmlText() != null ? emailData.getHtmlText() : emailData.getPlainText();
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
                            
                    transactionRepository.save(tx);
                    String logMessage = "Successfully parsed transaction: " + parsedTx.getAmount() + " to " + parsedTx.getDescription()
                            + (category != null ? " (Category: " + category.getName() + ")" : "");
                    insertTransactionIntegrationLog(user, sender, logMessage, "SUCCESS");
                    
                    return WebhookResponse.builder()
                            .status("SUCCESS")
                            .message("Successfully parsed and saved BCA transaction")
                            .build();
                } catch (Exception e) {
                    insertTransactionIntegrationLog(user, sender, "Failed parsing BCA email: " + e.getMessage(), "FAILED");
                    throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Failed parsing BCA email: " + e.getMessage());
                }
            }

            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Email not recognized");
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, e.getMessage());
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

    private void insertTransactionIntegrationLog(User user, String sender, String content, String status) {
        transactionIntegrationLogRepository.save(
                TransactionIntegrationLog.builder()
                        .user(user)
                        .sender(sender)
                        .status(status)
                        .timestamp(LocalDateTime.now())
                        .content(content)
                        .build()
        );
    }

    private void insertOrUpdateTransactionIntegration(User user, String status, String name) {
        TransactionIntegration transactionIntegration = transactionIntegrationRepository.findByIntegrationNameAndUser_Id(name, user.getId());
        if (transactionIntegration != null) {
            transactionIntegration.setStatus(status);
            transactionIntegrationRepository.save(transactionIntegration);
            return;
        }

        transactionIntegrationRepository.save(
                TransactionIntegration.builder()
                        .user(user)
                        .integrationName(name)
                        .status(status)
                        .integrationDate(LocalDateTime.now())
                        .build()
        );
    }
}
