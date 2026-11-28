package com.financetracker.features.transaction.parser.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ParsedTransaction {
    private String date;
    private String description;
    private String amount;
    private String type;
}
