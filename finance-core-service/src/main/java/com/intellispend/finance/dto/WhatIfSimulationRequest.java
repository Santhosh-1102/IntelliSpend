package com.intellispend.finance.dto;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record WhatIfSimulationRequest(
        @DecimalMin(value = "0.00", message = "Extra monthly savings cannot be negative")
        BigDecimal extraMonthlySavings,

        BigDecimal incomeChangePercent,

        Map<String, BigDecimal> categoryReductionPercents,

        @DecimalMin(value = "0.00", message = "One-time purchase amount cannot be negative")
        BigDecimal oneTimePurchaseAmount,

        @NotNull(message = "Horizon months is required")
        @Min(value = 1, message = "Horizon must be at least 1 month")
        @Max(value = 120, message = "Horizon cannot exceed 120 months")
        Integer horizonMonths
) {
    public record MonthlyProjectionPoint(
            int monthIndex,
            BigDecimal baselineCumulativeSavings,
            BigDecimal simulatedCumulativeSavings
    ) {
    }

    public record WhatIfSimulationResponse(
            BigDecimal currentNetWorth,
            BigDecimal baselineMonthlyIncome,
            BigDecimal baselineMonthlyExpense,
            BigDecimal simulatedMonthlyIncome,
            BigDecimal simulatedMonthlyExpense,
            BigDecimal simulatedMonthlySavings,
            BigDecimal projectedEndingBalance,
            BigDecimal deltaVsBaseline,
            boolean affordable,
            String verdict,
            List<String> assumptions,
            List<MonthlyProjectionPoint> trajectory
    ) {
    }
}
