package com.financetracker.features.webhook.controller;

import com.financetracker.features.transaction.service.TransactionService;
import com.financetracker.features.webhook.model.CreateTransactionWebhookRequest;
import com.financetracker.features.webhook.model.EmailForwardRequest;
import com.financetracker.features.webhook.model.WebhookResponse;
import com.financetracker.features.webhook.service.WebhookService;
import com.financetracker.util.WebResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;

@RestController
@RequestMapping("/api/v1/webhook")
@RequiredArgsConstructor
public class WebhookController {

    private final TransactionService transactionService;
    private final WebhookService webhookService;

    @PreAuthorize("hasAuthority('WEBHOOK_CREATE') or hasRole('ADMIN')")
    @PostMapping(path = "/email-transaction", produces = MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<WebhookResponse> create(@Valid @RequestBody CreateTransactionWebhookRequest request, Principal principal) {
        WebhookResponse response = transactionService.createTransactionFromEmail(request, principal);
        return WebResponse.<WebhookResponse>builder().data(response).build();
    }

    @PreAuthorize("hasAuthority('WEBHOOK_CREATE') or hasRole('ADMIN')")
    @PostMapping(value = "/email-forward", produces =  MediaType.APPLICATION_JSON_VALUE, consumes = MediaType.APPLICATION_JSON_VALUE)
    public WebResponse<WebhookResponse> handleForwardEmail(@Valid @RequestBody EmailForwardRequest request, Principal principal) {
        WebhookResponse response = webhookService.handleEmailForward(request, principal);
        return WebResponse.<WebhookResponse>builder().data(response).build();
    }
}
