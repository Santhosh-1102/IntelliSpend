package com.intellispend.ai.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.fasterxml.jackson.databind.JsonNode;
import com.intellispend.ai.dto.CopilotChatRequest.FinancialContext;
import com.intellispend.ai.service.LlmClient;

@Component
public class GeminiLlmClient implements LlmClient {

    private static final Logger log = LoggerFactory.getLogger(GeminiLlmClient.class);
    private static final Pattern AMOUNT_PATTERN = Pattern.compile("(?:₹|rs\\.?|inr|\\$)?\\s*([0-9][0-9,]*(?:\\.[0-9]{1,2})?)", Pattern.CASE_INSENSITIVE);

    private final RestClient restClient;
    private final String apiKey;
    private final String model;

    public GeminiLlmClient(
            RestClient.Builder restClientBuilder,
            @Value("${app.gemini.base-url:https://generativelanguage.googleapis.com/v1beta}") String baseUrl,
            @Value("${app.gemini.api-key:}") String apiKey,
            @Value("${app.gemini.model:gemini-2.0-flash}") String model) {
        this.restClient = restClientBuilder.baseUrl(baseUrl).build();
        this.apiKey = apiKey != null ? apiKey.trim() : "";
        this.model = model;
    }

    @Override
    public LlmReply generateFinancialAdvice(
            String question,
            FinancialContext context,
            List<String> retrievedSnippets) {
        if (!apiKey.isBlank()) {
            try {
                String prompt = buildPrompt(question, context, retrievedSnippets);
                Map<String, Object> body = Map.of(
                        "contents", List.of(Map.of(
                                "parts", List.of(Map.of("text", prompt))
                        ))
                );
                JsonNode response = restClient.post()
                        .uri(uriBuilder -> uriBuilder
                                .path("/models/{model}:generateContent")
                                .queryParam("key", apiKey)
                                .build(model))
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(body)
                        .retrieve()
                        .body(JsonNode.class);

                String text = extractGeminiText(response);
                if (text != null && !text.isBlank()) {
                    return new LlmReply(text, "GEMINI:" + model, buildHighlights(context));
                }
            } catch (Exception ex) {
                log.warn("Gemini API call failed; falling back to local Financial Context Engine: {}", ex.getMessage());
            }
        }
        return deterministicFallback(question, context, retrievedSnippets);
    }

    private String extractGeminiText(JsonNode root) {
        if (root == null) {
            return null;
        }
        JsonNode candidates = root.path("candidates");
        if (candidates.isArray() && !candidates.isEmpty()) {
            JsonNode parts = candidates.get(0).path("content").path("parts");
            if (parts.isArray() && !parts.isEmpty()) {
                return parts.get(0).path("text").asText(null);
            }
        }
        return null;
    }

    private String buildPrompt(String question, FinancialContext context, List<String> snippets) {
        StringBuilder sb = new StringBuilder();
        sb.append("You are IntelliSpend AI, a personal financial intelligence assistant. ")
                .append("Give clear, numbers-first recommendations without making definitive fraud or legal claims.\n\n")
                .append("User Question: ").append(question).append("\n");
        if (context != null) {
            sb.append("Financial Context: monthlyIncome=").append(context.monthlyIncome())
                    .append(", monthlyExpenses=").append(context.monthlyExpenses())
                    .append(", liquidSavings=").append(context.liquidSavings())
                    .append(", upcomingCommitments=").append(context.upcomingCommitments())
                    .append(", topCategories=").append(context.topCategories()).append("\n");
        }
        if (snippets != null && !snippets.isEmpty()) {
            sb.append("Retrieved User Documents:\n");
            for (int i = 0; i < snippets.size(); i++) {
                sb.append("[").append(i + 1).append("] ").append(snippets.get(i)).append("\n");
            }
        }
        return sb.toString();
    }

    private LlmReply deterministicFallback(
            String question,
            FinancialContext context,
            List<String> snippets) {
        List<String> highlights = buildHighlights(context);
        StringBuilder answer = new StringBuilder();

        if (snippets != null && !snippets.isEmpty() && context == null) {
            answer.append("Based on your uploaded financial documents: ")
                    .append(snippets.get(0));
            if (snippets.size() > 1) {
                answer.append(" Additional context: ").append(snippets.get(1));
            }
            return new LlmReply(answer.toString(), "CONTEXT_ENGINE_FALLBACK", highlights);
        }

        BigDecimal income = context != null && context.monthlyIncome() != null ? context.monthlyIncome() : BigDecimal.ZERO;
        BigDecimal expenses = context != null && context.monthlyExpenses() != null ? context.monthlyExpenses() : BigDecimal.ZERO;
        BigDecimal savings = context != null && context.liquidSavings() != null ? context.liquidSavings() : BigDecimal.ZERO;
        BigDecimal commitments = context != null && context.upcomingCommitments() != null ? context.upcomingCommitments() : BigDecimal.ZERO;

        BigDecimal monthlySurplus = income.subtract(expenses);
        BigDecimal availableBuffer = savings.add(monthlySurplus).subtract(commitments);
        BigDecimal askedAmount = extractAmount(question);

        if (askedAmount != null && question.toLowerCase().contains("afford")) {
            BigDecimal postPurchaseBuffer = availableBuffer.subtract(askedAmount);
            boolean comfortable = postPurchaseBuffer.compareTo(expenses) >= 0;
            boolean feasible = postPurchaseBuffer.compareTo(BigDecimal.ZERO) >= 0;
            answer.append(String.format(
                    "Affordability Assessment for %s: Your monthly surplus is %s (Income %s - Expenses %s). "
                            + "After accounting for liquid savings (%s) and upcoming commitments (%s), available buffer is %s. ",
                    askedAmount.setScale(2, RoundingMode.HALF_UP),
                    monthlySurplus.setScale(2, RoundingMode.HALF_UP),
                    income.setScale(2, RoundingMode.HALF_UP),
                    expenses.setScale(2, RoundingMode.HALF_UP),
                    savings.setScale(2, RoundingMode.HALF_UP),
                    commitments.setScale(2, RoundingMode.HALF_UP),
                    availableBuffer.setScale(2, RoundingMode.HALF_UP)
            ));
            if (comfortable) {
                answer.append("Recommendation: YES, affordable while maintaining at least 1 month of expense reserves (remaining buffer: ")
                        .append(postPurchaseBuffer.setScale(2, RoundingMode.HALF_UP)).append(").");
            } else if (feasible) {
                answer.append("Recommendation: CAUTION — technically feasible, but it leaves a thin emergency buffer of ")
                        .append(postPurchaseBuffer.setScale(2, RoundingMode.HALF_UP))
                        .append(". Consider splitting across 2-3 months.");
            } else {
                answer.append("Recommendation: NOT ADVISED right now — this purchase would create a shortfall of ")
                        .append(postPurchaseBuffer.abs().setScale(2, RoundingMode.HALF_UP))
                        .append(" relative to your liquid buffer.");
            }
        } else {
            answer.append(String.format(
                    "Financial Summary: Monthly income is %s, monthly expenses are %s (net monthly surplus: %s), and liquid savings stand at %s.",
                    income.setScale(2, RoundingMode.HALF_UP),
                    expenses.setScale(2, RoundingMode.HALF_UP),
                    monthlySurplus.setScale(2, RoundingMode.HALF_UP),
                    savings.setScale(2, RoundingMode.HALF_UP)
            ));
            if (snippets != null && !snippets.isEmpty()) {
                answer.append(" Relevant document insight: ").append(snippets.get(0));
            }
        }

        return new LlmReply(answer.toString(), "CONTEXT_ENGINE_FALLBACK", highlights);
    }

    private List<String> buildHighlights(FinancialContext context) {
        if (context == null) {
            return List.of();
        }
        List<String> list = new ArrayList<>();
        if (context.monthlyIncome() != null && context.monthlyExpenses() != null) {
            BigDecimal surplus = context.monthlyIncome().subtract(context.monthlyExpenses());
            list.add("Monthly net surplus: " + surplus.setScale(2, RoundingMode.HALF_UP));
        }
        if (context.liquidSavings() != null) {
            list.add("Liquid savings: " + context.liquidSavings().setScale(2, RoundingMode.HALF_UP));
        }
        if (context.upcomingCommitments() != null) {
            list.add("Upcoming commitments: " + context.upcomingCommitments().setScale(2, RoundingMode.HALF_UP));
        }
        return list;
    }

    private BigDecimal extractAmount(String text) {
        Matcher matcher = AMOUNT_PATTERN.matcher(text);
        BigDecimal best = null;
        while (matcher.find()) {
            String numeric = matcher.group(1).replace(",", "");
            try {
                BigDecimal val = new BigDecimal(numeric);
                if (best == null || val.compareTo(best) > 0) {
                    best = val;
                }
            } catch (NumberFormatException ignored) {
                // ignore malformed token
            }
        }
        return best;
    }
}
