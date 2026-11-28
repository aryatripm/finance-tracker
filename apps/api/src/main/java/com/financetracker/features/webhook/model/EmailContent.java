package com.financetracker.features.webhook.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EmailContent {
    private String sender;
    private String subject;
    private String plainText;
    private String htmlText;
}
