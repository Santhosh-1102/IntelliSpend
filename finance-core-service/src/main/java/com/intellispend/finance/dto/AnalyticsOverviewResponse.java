package com.intellispend.finance.dto;

import java.math.BigDecimal;
import java.util.List;

public record AnalyticsOverviewResponse(
        int year,
        int month,
        BigDecimal totalIncome,
        BigDecimal totalExpense,
        BigDecimal netSavings,
        BigDecimal savingsRatePercent,
        BigDecimal netWorth,
        List<CategoryTotal> categoryBreakdown,
        List<MerchantTotal> topMerchants,
        List<MonthlyTrendPoint> monthlyTrend
) {
    public record CategoryTotal(String category, BigDecimal totalAmount, BigDecimal sharePercent) {
    }

    public record MerchantTotal(String merchant, BigDecimal totalAmount, long transactionCount) {
    }

    public record MonthlyTrendPoint(String month, BigDecimal income, BigDecimal expense, BigDecimal savings) {
    }
}
