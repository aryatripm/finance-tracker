package com.financetracker.features.transaction.parser.bca;

import com.financetracker.features.transaction.parser.BankStatementParser;
import com.financetracker.features.transaction.parser.model.ParsedTransaction;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import java.time.Year;
import java.util.ArrayList;
import java.util.List;

@Component
@Order(1)
public class BcaCreditCardStatementParser implements BankStatementParser {

    private static final String STATEMENT_TYPE = "REKENING KARTU KREDIT";
    private static final String HEADER_MARKER = "TANGGAL TRANSAKSI PEMBUKUAN KETERANGAN JUMLAH (RP)";
    private static final String PERIOD_PREFIX = "TANGGAL REKENING :";
    private static final String ADS_CUTOFF_MARKER = "INFORMASI KARTU KREDIT";

    @Override
    public boolean supports(String text) {
        return text != null && text.toUpperCase().contains(STATEMENT_TYPE);
    }

    @Override
    public List<ParsedTransaction> parse(String text) {
        List<ParsedTransaction> transactions = new ArrayList<>();
        if (text == null || text.isBlank()) {
            return transactions;
        }

        int adsIndex = text.indexOf(ADS_CUTOFF_MARKER);
        String cleanContent = adsIndex != -1 ? text.substring(0, adsIndex) : text;

        cleanContent = cleanContent.replace(
                "TANGGAL\r\nTRANSAKSI PEMBUKUAN\r\nKETERANGAN JUMLAH (RP)",
                HEADER_MARKER
        );

        String[] lines = cleanContent.split("\\r?\\n");
        String period = BcaParserHelper.extractPeriod(lines, PERIOD_PREFIX);
        if (period == null || period.isBlank()) {
            return transactions;
        }

        String year = resolveYear(period);
        List<String> headerRemoved = BcaParserHelper.removePdfHeader(lines, STATEMENT_TYPE, HEADER_MARKER);
        List<String> transactionLines = BcaParserHelper.getTransactionLines(headerRemoved);

        for (String line : transactionLines) {
            String[] tokens = line.split(" ");
            if (tokens.length == 0 || !tokens[0].contains("-")) {
                continue;
            }

            String[] dateParts = tokens[0].split("-");
            String day = dateParts[0];
            String month = BcaParserHelper.convertMonthToNumber(dateParts[1]);
            String date = year + "-" + month + "-" + day;

            String amount = BcaParserHelper.extractCreditCardAmount(tokens);
            String type = BcaParserHelper.determineTransactionType(tokens);
            String description = line.length() >= 14 ? line.substring(14).trim() : line.trim();

            transactions.add(ParsedTransaction.builder()
                    .date(date)
                    .description(description)
                    .amount(amount)
                    .type(type)
                    .build());
        }

        return transactions;
    }

    private String resolveYear(String period) {
        String[] periodParts = period.split(" ");
        if (periodParts.length < 3) {
            return String.valueOf(Year.now().getValue());
        }
        if ("JANUARI".equalsIgnoreCase(periodParts[1])) {
            return String.valueOf(Integer.parseInt(periodParts[2]) - 1);
        } else {
            return periodParts[2];
        }
    }
}
