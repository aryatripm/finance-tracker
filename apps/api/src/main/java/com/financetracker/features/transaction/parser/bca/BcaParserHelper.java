package com.financetracker.features.transaction.parser.bca;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class BcaParserHelper {

    private static final Map<String, String> MONTH_MAP = Map.ofEntries(
            Map.entry("JAN", "01"),
            Map.entry("FEB", "02"),
            Map.entry("MAR", "03"),
            Map.entry("APR", "04"),
            Map.entry("MEI", "05"),
            Map.entry("JUN", "06"),
            Map.entry("JUL", "07"),
            Map.entry("AUG", "08"),
            Map.entry("SEP", "09"),
            Map.entry("OKT", "10"),
            Map.entry("NOV", "11"),
            Map.entry("DES", "12")
    );

    private static final String CREDIT_CARD_AMOUNT_PATTERN = "[\\d.]+";
    private static final String DEBIT_AMOUNT_PATTERN = "[\\d,]+[.]\\d{2}";

    private BcaParserHelper() {
        // Utility class
    }

    public static String convertMonthToNumber(String monthAbbr) {
        if (monthAbbr == null) {
            return "00";
        }
        return MONTH_MAP.getOrDefault(monthAbbr.toUpperCase(), "00");
    }

    public static String determineTransactionType(String[] tokens) {
        if (tokens == null) {
            return "EXPENSE";
        }
        for (String token : tokens) {
            if ("CR".equalsIgnoreCase(token)) {
                return "INCOME";
            } else if ("DB".equalsIgnoreCase(token)) {
                return "EXPENSE";
            }
        }
        return "EXPENSE";
    }

    public static String extractCreditCardAmount(String[] tokens) {
        if (tokens == null) {
            return null;
        }
        // In CC statements, the amount is at the end of the string (before optional CR)
        // We take the FIRST match from the end to avoid mistakenly parsing numbers in description
        for (int i = tokens.length - 1; i >= 0; i--) {
            if ("CR".equalsIgnoreCase(tokens[i]) || "DB".equalsIgnoreCase(tokens[i])) {
                continue;
            }
            if (tokens[i].matches(CREDIT_CARD_AMOUNT_PATTERN)) {
                return tokens[i].replace(".", "") + ".00";
            } else {
                break;
            }
        }
        return null;
    }

    public static String extractDebitAmount(String[] tokens) {
        if (tokens == null) {
            return null;
        }
        String amount = null;
        // In debit statements, there may be a balance amount at the end, so we loop backwards
        // and keep updating the amount until we hit a non-matching token (like description)
        for (int i = tokens.length - 1; i >= 0; i--) {
            if ("CR".equalsIgnoreCase(tokens[i]) || "DB".equalsIgnoreCase(tokens[i])) {
                continue;
            }
            if (tokens[i].matches(DEBIT_AMOUNT_PATTERN)) {
                amount = tokens[i].replace(",", "");
            } else {
                break;
            }
        }
        return amount;
    }

    public static String extractPeriod(String[] lines, String prefix) {
        if (lines == null || prefix == null) {
            return null;
        }
        for (String line : lines) {
            if (line.trim().startsWith(prefix)) {
                return line.trim().substring(prefix.length()).trim();
            }
        }
        return null;
    }

    public static List<String> removePdfHeader(String[] lines, String pdfType, String headerPattern) {
        List<String> result = new ArrayList<>();
        if (lines == null) {
            return result;
        }

        boolean headerFound = true;
        for (String line : lines) {
            if (line.trim().equals(pdfType)) {
                headerFound = true;
            } else if (line.trim().equals(headerPattern)) {
                headerFound = false;
            }

            if (!headerFound &&
                    !line.contains("TANGGAL KETERANGAN CBG MUTASI SALDO") &&
                    !line.contains("TANGGAL TRANSAKSI PEMBUKUAN KETERANGAN JUMLAH (RP)") &&
                    !line.contains("Bersambung ke halaman berikut") &&
                    !line.contains("TOTAL") &&
                    !line.contains("% SUKU BUNGA") &&
                    line.length() >= 3 &&
                    !line.split(" ")[0].matches("\\w{4}-\\w{4}-\\w{4}-\\w{4}") &&
                    !line.matches("\\d+\\s/\\s\\d+")) {
                result.add(line);
            }
        }
        return result;
    }

    public static List<String> getTransactionLines(List<String> lines) {
        List<String> result = new ArrayList<>();
        if (lines == null) {
            return result;
        }

        for (int i = 0; i < lines.size(); i++) {
            String currentLine = lines.get(i);
            if (currentLine.contains("Bersambung ke halaman berikut") || currentLine.isBlank()) {
                continue;
            }

            // Debit statement line format: starts with dd/MM (e.g. 05/08)
            if (currentLine.split(" ")[0].matches("\\d+/\\d+")) {
                StringBuilder temp = new StringBuilder(currentLine);
                while (i + 1 < lines.size() && !lines.get(i + 1).split(" ")[0].matches("\\d+/\\d+")) {
                    temp.append(" ").append(lines.get(i + 1));
                    i++;
                }
                result.add(temp.toString());
            }

            // Credit card statement line format: starts with dd-MMM (e.g. 15-JAN)
            if (currentLine.split(" ")[0].matches("\\d{2}-[A-Z]+")) {
                result.add(currentLine);
            }
        }
        return result;
    }
}
