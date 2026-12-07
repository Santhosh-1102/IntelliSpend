package com.intellispend.finance.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SavingsGoalResponse(
        Long id,
        Long userId,
        String name,
        BigDecimal targetAmount,
        BigDecimal currentAmount,
        BigDecimal remainingAmount,
        BigDecimal progressPercent,
        LocalDate targetDate,
        BigDecimal monthlyContribution
) {
}
