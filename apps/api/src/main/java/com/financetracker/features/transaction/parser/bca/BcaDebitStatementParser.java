package com.financetracker.features.transaction.parser.bca;

import com.financetracker.features.transaction.parser.BankStatementParser;
import com.financetracker.features.transaction.parser.model.ParsedTransaction;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
@Order(2)
public class BcaDebitStatementParser implements BankStatementParser {

    private static final String SPLIT_DELIMITER_REGEX =
            "SALDO AWAL\\s*:\\s*[\\d,.]+\\s+MUTASI CR\\s*:\\s*[\\d,.]+(?:\\s+\\d+)?\\s+MUTASI DB\\s*:\\s*[\\d,.]+(?:\\s+\\d+)?\\s+SALDO AKHIR\\s*:\\s*[\\d,.]+";
    private static final String HEADER_MARKER = "TANGGAL KETERANGAN CBG MUTASI SALDO";
    private static final String PERIOD_PREFIX = "PERIODE :";

    @Override
    public boolean supports(String text) {
        if (text == null) {
            return false;
        }
        // Fallback for BCA bank account statements that are not credit cards
        boolean isCreditCard = text.toUpperCase().contains("REKENING KARTU KREDIT");
        return !isCreditCard;
    }

    @Override
    public List<ParsedTransaction> parse(String text) {
        List<ParsedTransaction> transactions = new ArrayList<>();
        if (text == null || text.isBlank()) {
            return transactions;
        }

        String[] parts = text.split(SPLIT_DELIMITER_REGEX);

        for (String part : parts) {
            if (part.contains("FASILITAS :") || part.isBlank()) {
                continue;
            }

            // Trim part before splitting to ensure lines[0] is not empty due to split delimiters
            String[] lines = part.trim().split("\\r?\\n");
            if (lines.length == 0) {
                continue;
            }

            String pdfType = lines[0].trim();
            String period = BcaParserHelper.extractPeriod(lines, PERIOD_PREFIX);
            if (period == null || period.isBlank()) {
                continue;
            }

            String[] periodParts = period.split(" ");
            String year = periodParts.length > 1 ? periodParts[1] : periodParts[0];

            List<String> headerRemoved = BcaParserHelper.removePdfHeader(lines, pdfType, HEADER_MARKER);
            List<String> transactionLines = BcaParserHelper.getTransactionLines(headerRemoved);

            for (String transactionLine : transactionLines) {
                if (transactionLine.trim().contains("SALDO AWAL")) {
                    continue;
                }

                String[] tokens = transactionLine.split(" ");
                if (tokens.length == 0 || !tokens[0].contains("/")) {
                    continue;
                }

                String[] dateParts = tokens[0].split("/");
                String day = dateParts[0];
                String month = dateParts[1];
                String date = year + "-" + month + "-" + day;

                String amount = BcaParserHelper.extractDebitAmount(tokens);
                String type = BcaParserHelper.determineTransactionType(tokens);

                int startIdx = Math.min(tokens[0].length(), transactionLine.length());
                int endIdx = Math.max(startIdx, transactionLine.length() - tokens[tokens.length - 1].length());
                String description = transactionLine.substring(startIdx, endIdx).trim();

                transactions.add(ParsedTransaction.builder()
                        .date(date)
                        .description(description)
                        .amount(amount)
                        .type(type)
                        .build());
            }
        }

        return transactions;
    }
}
