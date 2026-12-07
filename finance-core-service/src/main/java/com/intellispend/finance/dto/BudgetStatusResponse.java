package com.intellispend.finance.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BudgetStatusResponse(
        Long id,
        Long userId,
        String category,
        LocalDate budgetMonth,
        BigDecimal limitAmount,
        BigDecimal spentAmount,
        BigDecimal remainingAmount,
        BigDecimal utilizationPercent,
        int alertThresholdPercent,
        boolean thresholdReached,
        boolean exceeded,
        Integer estimatedDaysUntilExhausted,
        String description
) {
}
