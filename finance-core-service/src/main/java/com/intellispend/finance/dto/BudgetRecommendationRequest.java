package com.intellispend.finance.dto;

import java.math.BigDecimal;
import java.util.List;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

public record BudgetRecommendationRequest(
        @NotNull(message = "Monthly income is required")
        @DecimalMin(value = "1.00", message = "Monthly income must be positive")
        BigDecimal monthlyIncome
) {
    public record SuggestedCategoryBudget(
            String category,
            BigDecimal suggestedAmount,
            BigDecimal historicalAverage,
            String rationale
    ) {
    }

    public record BudgetRecommendationResponse(
            BigDecimal monthlyIncome,
            BigDecimal recommendedSavings,
            List<SuggestedCategoryBudget> allocations,
            String advisoryNote
    ) {
    }
}
