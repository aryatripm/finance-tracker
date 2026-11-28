package com.financetracker.features.transaction.parser.bca;

import com.financetracker.features.transaction.parser.model.ParsedTransaction;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class BcaEmailParser {

    public ParsedTransaction parse(String htmlContent) throws Exception {
        htmlContent = htmlContent.replace("&nbsp;", " ");

        Pattern pStatus = Pattern.compile("Status</td>\\s*<td[^>]*>:\\s*</td>\\s*<td[^>]*>(?:\\s*<span[^>]*>)?\\s*([^<]+)\\s*(?:</span>)?\\s*</td>", Pattern.CASE_INSENSITIVE);
        Pattern pReceiver = Pattern.compile("(?:Pembayaran Ke|Nama Penerima|Nama Perusahaan/Produk|Merchant / ATM|Nama|Nama Pelanggan)</td>\\s*<td[^>]*>:\\s*</td>\\s*<td[^>]*>(?:\\s*<span[^>]*>)?\\s*([^<]+)\\s*(?:</span>)?\\s*</td>", Pattern.CASE_INSENSITIVE);
        Pattern pDate = Pattern.compile("(?:Tanggal Transaksi|Pada Tanggal|Tgl/Jam)</td>\\s*<td[^>]*>:\\s*</td>\\s*<td[^>]*>(?:\\s*<span[^>]*>)?\\s*([^<]+)\\s*(?:</span>)?\\s*</td>", Pattern.CASE_INSENSITIVE);
        Pattern pAmount1 = Pattern.compile("(?:Total Bayar|Nominal Tujuan|Sejumlah|Jumlah)</td>\\s*<td[^>]*>:\\s*</td>\\s*<td[^>]*>(?:\\s*<span[^>]*>)?\\s*(?:IDR|Rp)\\s*([\\d,.]+)\\s*(?:</span>)?\\s*</td>", Pattern.CASE_INSENSITIVE);
        Pattern pAmount2 = Pattern.compile("(?:Total Bayar|Nominal Tujuan|Sejumlah|Jumlah)</td>\\s*<td[^>]*>:\\s*</td>\\s*<td[^>]*>\\s*(?:IDR|Rp)\\s*</td>\\s*<td[^>]*>\\s*([\\d,.]+)\\s*</td>", Pattern.CASE_INSENSITIVE);
        
        Pattern pType = Pattern.compile("(?:Jenis Transaksi|Type Transaksi)</td>\\s*<td[^>]*>:\\s*</td>\\s*<td[^>]*>(?:\\s*<span[^>]*>)?\\s*(.*?)\\s*(?:</span>)?\\s*</td>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
        Pattern pProduct = Pattern.compile("Produk</td>\\s*<td[^>]*>:\\s*</td>\\s*<td[^>]*>(?:\\s*<span[^>]*>)?\\s*(.*?)\\s*(?:</span>)?\\s*</td>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);
        Pattern pBerita = Pattern.compile("Berita</td>\\s*<td[^>]*>:\\s*</td>\\s*<td[^>]*>(?:\\s*<span[^>]*>)?\\s*(.*?)\\s*(?:</span>)?\\s*</td>", Pattern.CASE_INSENSITIVE | Pattern.DOTALL);

        String status = extract(pStatus, htmlContent);
        if (status == null) {
            Pattern pTitle = Pattern.compile("<title>([^<]*)</title>", Pattern.CASE_INSENSITIVE);
            Matcher mTitle = pTitle.matcher(htmlContent);
            if (mTitle.find()) {
                String title = mTitle.group(1).toUpperCase();
                if (title.contains("BERHASIL")) {
                    status = "Berhasil";
                } else if (title.contains("GAGAL")) {
                    status = "Gagal";
                }
            }
        }

        if (status == null || !status.equalsIgnoreCase("Berhasil")) {
            throw new Exception("Transaction status is not successful or not found.");
        }
        
        String receiver = extract(pReceiver, htmlContent);
        String typeStr = extract(pType, htmlContent);
        String productStr = extract(pProduct, htmlContent);
        String beritaStr = extract(pBerita, htmlContent);
        
        if (typeStr != null) typeStr = typeStr.replaceAll("<[^>]+>", " ").replaceAll("\\s+", " ").trim();
        if (productStr != null) productStr = productStr.replaceAll("<[^>]+>", " ").replaceAll("\\s+", " ").trim();
        if (beritaStr != null) beritaStr = beritaStr.replaceAll("<[^>]+>", " ").replaceAll("\\s+", " ").trim();
        
        List<String> descParts = new ArrayList<>();
        if (receiver != null && !receiver.isEmpty()) descParts.add(receiver);
        if (typeStr != null && !typeStr.isEmpty()) descParts.add(typeStr);
        if (productStr != null && !productStr.isEmpty()) descParts.add(productStr);
        if (beritaStr != null && !beritaStr.isEmpty()) descParts.add(beritaStr);
        
        String finalDescription = String.join(" - ", descParts);

        String dateStr = extract(pDate, htmlContent);
        String amountStr = extract(pAmount1, htmlContent);
        if (amountStr == null) {
            amountStr = extract(pAmount2, htmlContent);
        }
        
        if (amountStr != null) {
            amountStr = normalizeAmount(amountStr);
        }
        
        String isoDate = "";
        if (dateStr != null) {
            try {
                if (dateStr.matches("\\d{2}-\\d{2}-\\d{4} \\d{2}:\\d{2}:\\d{2} WIB")) {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss 'WIB'");
                    LocalDateTime dateTime = LocalDateTime.parse(dateStr, formatter);
                    isoDate = dateTime.toLocalDate().toString();
                } else if (dateStr.matches("\\d{2}/\\d{2}/\\d{4} \\d{2}:\\d{2}:\\d{2}")) {
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");
                    LocalDateTime dateTime = LocalDateTime.parse(dateStr, formatter);
                    isoDate = dateTime.toLocalDate().toString();
                } else {
                    String normalizedDateStr = convertToEnglishMonth(dateStr);
                    DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm:ss", Locale.US);
                    LocalDateTime dateTime = LocalDateTime.parse(normalizedDateStr, formatter);
                    isoDate = dateTime.toLocalDate().toString();
                }
            } catch (Exception e) {
                isoDate = dateStr;
            }
        }
        
        return ParsedTransaction.builder()
                .description(finalDescription)
                .amount(amountStr)
                .date(isoDate)
                .type("EXPENSE")
                .build();
    }
    
    private String extract(Pattern p, String html) {
        Matcher m = p.matcher(html);
        if (m.find()) return m.group(1).trim();
        return null;
    }

    private String normalizeAmount(String amountStr) {
        if (amountStr.contains(",") && amountStr.contains(".")) {
            int lastComma = amountStr.lastIndexOf(",");
            int lastDot = amountStr.lastIndexOf(".");
            if (lastDot > lastComma) {
                amountStr = amountStr.replace(",", "");
            } else {
                amountStr = amountStr.replace(".", "");
                amountStr = amountStr.replace(",", ".");
            }
        } else if (amountStr.contains(",")) {
            if (amountStr.matches(".*,\\d{1,2}$")) {
                amountStr = amountStr.replace(",", ".");
            } else {
                amountStr = amountStr.replace(",", "");
            }
        } else if (amountStr.contains(".")) {
            if (amountStr.matches(".*\\.\\d{3}")) {
                amountStr = amountStr.replace(".", "");
            }
        }
        return amountStr;
    }

    private String convertToEnglishMonth(String dateStr) {
        return dateStr
            .replace("Mei", "May")
            .replace("Agt", "Aug")
            .replace("Okt", "Oct")
            .replace("Nop", "Nov")
            .replace("Des", "Dec");
    }
}
