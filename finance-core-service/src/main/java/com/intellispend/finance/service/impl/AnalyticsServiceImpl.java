package com.intellispend.finance.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.intellispend.common.enums.TransactionType;
import com.intellispend.finance.dto.AnalyticsOverviewResponse;
import com.intellispend.finance.dto.AnalyticsOverviewResponse.CategoryTotal;
import com.intellispend.finance.dto.AnalyticsOverviewResponse.MerchantTotal;
import com.intellispend.finance.dto.AnalyticsOverviewResponse.MonthlyTrendPoint;
import com.intellispend.finance.repository.TransactionRepository;
import com.intellispend.finance.service.AccountService;
import com.intellispend.finance.service.AnalyticsService;

@Service
public class AnalyticsServiceImpl implements AnalyticsService {

    private final TransactionRepository transactionRepository;
    private final AccountService accountService;

    public AnalyticsServiceImpl(TransactionRepository transactionRepository, AccountService accountService) {
        this.transactionRepository = transactionRepository;
        this.accountService = accountService;
    }

    @Override
    @Transactional(readOnly = true)
    public AnalyticsOverviewResponse getOverview(Long userId, int year, int month) {
        YearMonth ym = YearMonth.of(year, month);
        LocalDateTime start = ym.atDay(1).atStartOfDay();
        LocalDateTime end = ym.plusMonths(1).atDay(1).atStartOfDay();

        BigDecimal totalIncome = transactionRepository.sumByUserAndTypeAndPeriod(
                userId, TransactionType.INCOME, start, end);
        BigDecimal totalExpense = transactionRepository.sumByUserAndTypeAndPeriod(
                userId, TransactionType.EXPENSE, start, end);
        BigDecimal netSavings = totalIncome.subtract(totalExpense);
        BigDecimal savingsRate = totalIncome.compareTo(BigDecimal.ZERO) > 0
                ? netSavings.multiply(BigDecimal.valueOf(100)).divide(totalIncome, 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        List<CategoryTotal> categoryBreakdown = transactionRepository.sumExpenseGroupedByCategory(userId, start, end)
                .stream()
                .map(row -> {
                    String cat = row[0].toString();
                    BigDecimal amt = (BigDecimal) row[1];
                    BigDecimal share = totalExpense.compareTo(BigDecimal.ZERO) > 0
                            ? amt.multiply(BigDecimal.valueOf(100)).divide(totalExpense, 2, RoundingMode.HALF_UP)
                            : BigDecimal.ZERO;
                    return new CategoryTotal(cat, amt, share);
                })
                .toList();

        List<MerchantTotal> topMerchants = transactionRepository.sumExpenseGroupedByMerchant(userId, start, end)
                .stream()
                .limit(10)
                .map(row -> new MerchantTotal(
                        row[0].toString(),
                        (BigDecimal) row[1],
                        ((Number) row[2]).longValue()))
                .toList();

        List<MonthlyTrendPoint> trend = new ArrayList<>();
        for (int i = 5; i >= 0; i--) {
            YearMonth pointYm = ym.minusMonths(i);
            LocalDateTime mStart = pointYm.atDay(1).atStartOfDay();
            LocalDateTime mEnd = pointYm.plusMonths(1).atDay(1).atStartOfDay();
            BigDecimal mIncome = transactionRepository.sumByUserAndTypeAndPeriod(
                    userId, TransactionType.INCOME, mStart, mEnd);
            BigDecimal mExpense = transactionRepository.sumByUserAndTypeAndPeriod(
                    userId, TransactionType.EXPENSE, mStart, mEnd);
            trend.add(new MonthlyTrendPoint(pointYm.toString(), mIncome, mExpense, mIncome.subtract(mExpense)));
        }

        BigDecimal netWorth = accountService.calculateNetWorth(userId);
        return new AnalyticsOverviewResponse(
                year,
                month,
                totalIncome,
                totalExpense,
                netSavings,
                savingsRate,
                netWorth,
                categoryBreakdown,
                topMerchants,
                trend
        );
    }
}
