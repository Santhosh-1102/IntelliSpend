package com.intellispend.ai.service.impl;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.StringReader;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;

import com.intellispend.ai.dto.ExtractedTransactionDto;
import com.intellispend.ai.service.TransactionExtractionService;
import com.intellispend.common.enums.TransactionType;
import com.intellispend.common.exception.BusinessRuleException;

@Service
public class TransactionExtractionServiceImpl implements TransactionExtractionService {

    private static final Pattern AMOUNT_PATTERN = Pattern.compile(
            "(?:₹|rs\\.?|inr|\\$)?\\s*([0-9][0-9,]*(?:\\.[0-9]{1,2})?)\\s*(?:rupees|rs|inr|usd)?",
            Pattern.CASE_INSENSITIVE);

    private static final Map<String, String> CATEGORY_KEYWORDS = Map.ofEntries(
            Map.entry("dinner", "FOOD"),
            Map.entry("lunch", "FOOD"),
            Map.entry("breakfast", "FOOD"),
            Map.entry("coffee", "FOOD"),
            Map.entry("swiggy", "FOOD"),
            Map.entry("zomato", "FOOD"),
            Map.entry("uber", "TRANSPORTATION"),
            Map.entry("ola", "TRANSPORTATION"),
            Map.entry("metro", "TRANSPORTATION"),
            Map.entry("fuel", "TRANSPORTATION"),
            Map.entry("rent", "RENT"),
            Map.entry("electricity", "UTILITIES"),
            Map.entry("internet", "UTILITIES"),
            Map.entry("netflix", "ENTERTAINMENT"),
            Map.entry("spotify", "ENTERTAINMENT"),
            Map.entry("movie", "ENTERTAINMENT"),
            Map.entry("amazon", "SHOPPING"),
            Map.entry("flipkart", "SHOPPING"),
            Map.entry("salary", "SALARY")
    );

    private static final List<String> KNOWN_MERCHANTS = List.of(
            "swiggy", "zomato", "uber", "ola", "netflix", "spotify", "amazon", "flipkart"
    );

    @Override
    public ExtractedTransactionDto extractFromText(String text) {
        String lower = text.toLowerCase();
        BigDecimal amount = extractFirstAmount(text);

        TransactionType type = (lower.contains("received") || lower.contains("salary")
                || lower.contains("credited") || lower.contains("income"))
                ? TransactionType.INCOME
                : TransactionType.EXPENSE;

        String merchant = KNOWN_MERCHANTS.stream()
                .filter(lower::contains)
                .findFirst()
                .map(this::capitalize)
                .orElse(null);

        String category = "OTHER";
        for (Map.Entry<String, String> entry : CATEGORY_KEYWORDS.entrySet()) {
            if (lower.contains(entry.getKey())) {
                category = entry.getValue();
                break;
            }
        }

        String paymentMethod = detectPaymentMethod(lower);
        LocalDate date = lower.contains("yesterday") ? LocalDate.now().minusDays(1) : LocalDate.now();
        String description = buildDescription(text, category, merchant);

        double confidence = 0.50;
        if (amount != null) {
            confidence += 0.25;
        }
        if (!"OTHER".equals(category)) {
            confidence += 0.15;
        }
        if (paymentMethod != null) {
            confidence += 0.10;
        }
        confidence = Math.min(0.99, confidence);
        boolean requiresConfirmation = amount == null || confidence < 0.80;

        return new ExtractedTransactionDto(
                amount,
                type,
                category,
                merchant,
                description,
                paymentMethod,
                date,
                confidence,
                requiresConfirmation
        );
    }

    @Override
    public List<ExtractedTransactionDto> extractFromCsv(String csvContent) {
        List<ExtractedTransactionDto> results = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new StringReader(csvContent))) {
            String line;
            boolean headerChecked = false;
            while ((line = reader.readLine()) != null) {
                if (line.isBlank()) {
                    continue;
                }
                String[] parts = line.split(",");
                if (!headerChecked) {
                    headerChecked = true;
                    if (parts[0].toLowerCase().contains("date")) {
                        continue;
                    }
                }
                if (parts.length < 3) {
                    continue;
                }
                LocalDate date = parseDateOrToday(parts[0].trim());
                String desc = parts[1].trim();
                BigDecimal amount = parseDecimal(parts[2].trim());
                TransactionType type = parts.length >= 4 && parts[3].trim().equalsIgnoreCase("CREDIT")
                        ? TransactionType.INCOME
                        : TransactionType.EXPENSE;
                ExtractedTransactionDto nlpHints = extractFromText(desc);
                results.add(new ExtractedTransactionDto(
                        amount != null ? amount.abs() : null,
                        type,
                        nlpHints.category(),
                        nlpHints.merchant(),
                        desc,
                        nlpHints.paymentMethod(),
                        date,
                        amount != null ? 0.90 : 0.45,
                        amount == null
                ));
            }
        } catch (IOException ex) {
            throw new BusinessRuleException("Failed to parse CSV content: " + ex.getMessage());
        }
        return results;
    }

    @Override
    public List<ExtractedTransactionDto> extractFromPdf(byte[] pdfBytes) {
        try (PDDocument document = Loader.loadPDF(pdfBytes)) {
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            List<ExtractedTransactionDto> items = new ArrayList<>();
            for (String line : text.split("\\r?\\n")) {
                if (line.isBlank()) {
                    continue;
                }
                BigDecimal amount = extractFirstAmount(line);
                if (amount != null && amount.compareTo(BigDecimal.ZERO) > 0) {
                    items.add(extractFromText(line));
                }
            }
            return items;
        } catch (IOException ex) {
            throw new BusinessRuleException("Unable to read PDF document: " + ex.getMessage());
        }
    }

    private BigDecimal extractFirstAmount(String text) {
        Matcher matcher = AMOUNT_PATTERN.matcher(text);
        while (matcher.find()) {
            String raw = matcher.group(1).replace(",", "");
            BigDecimal parsed = parseDecimal(raw);
            if (parsed != null && parsed.compareTo(BigDecimal.ZERO) > 0) {
                return parsed;
            }
        }
        return null;
    }

    private BigDecimal parseDecimal(String raw) {
        try {
            return new BigDecimal(raw.replaceAll("[^0-9.-]", ""));
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private LocalDate parseDateOrToday(String raw) {
        try {
            return LocalDate.parse(raw);
        } catch (Exception ex) {
            return LocalDate.now();
        }
    }

    private String detectPaymentMethod(String lower) {
        if (lower.contains("upi")) {
            return "UPI";
        }
        if (lower.contains("credit card")) {
            return "CREDIT_CARD";
        }
        if (lower.contains("debit card") || lower.contains("card")) {
            return "CARD";
        }
        if (lower.contains("cash")) {
            return "CASH";
        }
        if (lower.contains("netbanking") || lower.contains("neft") || lower.contains("imps")) {
            return "BANK_TRANSFER";
        }
        return null;
    }

    private String buildDescription(String text, String category, String merchant) {
        if (text.toLowerCase().contains("dinner")) {
            return "Dinner";
        }
        if (merchant != null) {
            return merchant + " (" + category + ")";
        }
        return text.length() > 80 ? text.substring(0, 80).trim() : text.trim();
    }

    private String capitalize(String s) {
        return Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }
}
