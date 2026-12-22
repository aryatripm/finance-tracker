package com.financetracker.features.auth.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

/**
 * Dispatches transactional emails via Spring JavaMailSender when SMTP is configured.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class EmailService {

    private final ObjectProvider<JavaMailSender> mailSenderProvider;

    @Value("${spring.mail.host:}")
    private String mailHost;

    @Value("${application.mail.from:noreply@localhost}")
    private String mailFrom;

    public void sendPasswordResetEmail(String toEmail, String username, String resetUrl, long expirationMinutes) {
        JavaMailSender mailSender = mailSenderProvider.getIfAvailable();
        if (mailSender == null || mailHost == null || mailHost.isBlank()) {
            log.warn("SMTP host is not configured (MAIL_HOST blank); skipping password reset email for user {}", username);
            return;
        }

        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(mailFrom);
        message.setTo(toEmail);
        message.setSubject("Reset your Finance Tracker password");
        message.setText(String.format(
                "Hi %s,%n%n"
                        + "We received a request to reset your Finance Tracker password.%n"
                        + "Open the link below within %d minutes to choose a new password:%n%n"
                        + "%s%n%n"
                        + "If you did not request a password reset, you can safely ignore this email.%n",
                username,
                expirationMinutes,
                resetUrl
        ));

        mailSender.send(message);
        log.info("Dispatched password reset email for user {}", username);
    }
}
