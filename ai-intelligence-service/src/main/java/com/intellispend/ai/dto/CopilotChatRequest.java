package com.intellispend.ai.dto;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CopilotChatRequest(
        Long conversationId,

        @NotBlank(message = "Question is required")
        @Size(max = 2000, message = "Question must not exceed 2000 characters")
        String question,

        FinancialContext financialContext
) {
    public record FinancialContext(
            BigDecimal monthlyIncome,
            BigDecimal monthlyExpenses,
            BigDecimal liquidSavings,
            BigDecimal upcomingCommitments,
            List<String> topCategories
    ) {
    }
}
