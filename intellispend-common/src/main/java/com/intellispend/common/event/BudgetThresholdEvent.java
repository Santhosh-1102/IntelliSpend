package com.intellispend.common.event;

import java.math.BigDecimal;
import java.time.Instant;

public record BudgetThresholdEvent(
        Long budgetId,
        Long userId,
        String category,
        BigDecimal budgetLimit,
        BigDecimal spentAmount,
        BigDecimal utilizationPercent,
        Instant publishedAt
) {
}
