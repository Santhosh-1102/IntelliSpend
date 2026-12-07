package com.intellispend.finance.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.intellispend.common.enums.TransactionType;
import com.intellispend.finance.dto.WhatIfSimulationRequest;
import com.intellispend.finance.dto.WhatIfSimulationRequest.MonthlyProjectionPoint;
import com.intellispend.finance.dto.WhatIfSimulationRequest.WhatIfSimulationResponse;
import com.intellispend.finance.repository.TransactionRepository;
import com.intellispend.finance.service.AccountService;
import com.intellispend.finance.service.SimulatorService;

@Service
public class SimulatorServiceImpl implements SimulatorService {

    private final TransactionRepository transactionRepository;
    private final AccountService accountService;

    public SimulatorServiceImpl(TransactionRepository transactionRepository, AccountService accountService) {
        this.transactionRepository = transactionRepository;
        this.accountService = accountService;
    }

    @Override
    @Transactional(readOnly = true)
    public WhatIfSimulationResponse simulate(Long userId, WhatIfSimulationRequest request) {
        LocalDateTime end = LocalDateTime.now();
        LocalDateTime start = end.minusMonths(3);

        BigDecimal trailingIncome = transactionRepository.sumByUserAndTypeAndPeriod(
                userId, TransactionType.INCOME, start, end);
        BigDecimal trailingExpense = transactionRepository.sumByUserAndTypeAndPeriod(
                userId, TransactionType.EXPENSE, start, end);

        BigDecimal baselineIncome = trailingIncome.divide(BigDecimal.valueOf(3), 2, RoundingMode.HALF_UP);
        BigDecimal baselineExpense = trailingExpense.divide(BigDecimal.valueOf(3), 2, RoundingMode.HALF_UP);
        BigDecimal baselineMonthlySavings = baselineIncome.subtract(baselineExpense);

        BigDecimal incomeChangePct = request.incomeChangePercent() != null
                ? request.incomeChangePercent()
                : BigDecimal.ZERO;
        BigDecimal simulatedIncome = baselineIncome.multiply(
                        BigDecimal.ONE.add(incomeChangePct.divide(BigDecimal.valueOf(100), 6, RoundingMode.HALF_UP)))
                .setScale(2, RoundingMode.HALF_UP);

        BigDecimal expenseReduction = computeCategoryReductions(userId, start, end, request.categoryReductionPercents());
        BigDecimal extraSavings = request.extraMonthlySavings() != null ? request.extraMonthlySavings() : BigDecimal.ZERO;
        BigDecimal simulatedExpense = baselineExpense.subtract(expenseReduction).max(BigDecimal.ZERO);
        BigDecimal simulatedMonthlySavings = simulatedIncome.subtract(simulatedExpense).add(extraSavings);

        BigDecimal netWorth = accountService.calculateNetWorth(userId);
        BigDecimal oneTimePurchase = request.oneTimePurchaseAmount() != null
                ? request.oneTimePurchaseAmount()
                : BigDecimal.ZERO;

        int months = request.horizonMonths();
        List<MonthlyProjectionPoint> trajectory = new ArrayList<>();
        BigDecimal baselineCum = netWorth;
        BigDecimal simCum = netWorth.subtract(oneTimePurchase);
        for (int m = 1; m <= months; m++) {
            baselineCum = baselineCum.add(baselineMonthlySavings);
            simCum = simCum.add(simulatedMonthlySavings);
            trajectory.add(new MonthlyProjectionPoint(
                    m,
                    baselineCum.setScale(2, RoundingMode.HALF_UP),
                    simCum.setScale(2, RoundingMode.HALF_UP)
            ));
        }

        BigDecimal projectedEnding = simCum.setScale(2, RoundingMode.HALF_UP);
        BigDecimal delta = projectedEnding.subtract(baselineCum).setScale(2, RoundingMode.HALF_UP);
        boolean affordable = projectedEnding.compareTo(BigDecimal.ZERO) >= 0
                && simulatedMonthlySavings.compareTo(BigDecimal.ZERO) >= 0;

        String verdict = buildVerdict(affordable, oneTimePurchase, projectedEnding, simulatedMonthlySavings);
        List<String> assumptions = List.of(
                "Baseline income & expenses averaged over the trailing 3 months",
                "One-time purchase (if any) is deducted in month 1",
                "No investment compounding or inflation adjustment applied"
        );

        return new WhatIfSimulationResponse(
                netWorth,
                baselineIncome,
                baselineExpense,
                simulatedIncome,
                simulatedExpense,
                simulatedMonthlySavings.setScale(2, RoundingMode.HALF_UP),
                projectedEnding,
                delta,
                affordable,
                verdict,
                assumptions,
                trajectory
        );
    }

    private BigDecimal computeCategoryReductions(
            Long userId,
            LocalDateTime start,
            LocalDateTime end,
            Map<String, BigDecimal> reductionPercents) {
        if (reductionPercents == null || reductionPercents.isEmpty()) {
            return BigDecimal.ZERO;
        }
        BigDecimal totalMonthlySavings = BigDecimal.ZERO;
        for (Object[] row : transactionRepository.sumExpenseGroupedByCategory(userId, start, end)) {
            String cat = row[0].toString().toUpperCase();
            BigDecimal pct = reductionPercents.get(cat);
            if (pct != null && pct.compareTo(BigDecimal.ZERO) > 0) {
                BigDecimal monthlyCatAvg = ((BigDecimal) row[1])
                        .divide(BigDecimal.valueOf(3), 4, RoundingMode.HALF_UP);
                BigDecimal boundedPct = pct.min(BigDecimal.valueOf(100));
                totalMonthlySavings = totalMonthlySavings.add(
                        monthlyCatAvg.multiply(boundedPct).divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP));
            }
        }
        return totalMonthlySavings;
    }

    private String buildVerdict(
            boolean affordable,
            BigDecimal oneTimePurchase,
            BigDecimal projectedEnding,
            BigDecimal simulatedMonthlySavings) {
        if (oneTimePurchase.compareTo(BigDecimal.ZERO) > 0) {
            return affordable
                    ? "Affordable: projected ending balance stays positive at " + projectedEnding + "."
                    : "High risk: purchase pushes projected balance negative or net monthly savings below zero.";
        }
        return simulatedMonthlySavings.compareTo(BigDecimal.ZERO) >= 0
                ? "Positive trajectory with projected monthly savings of " + simulatedMonthlySavings.setScale(2, RoundingMode.HALF_UP) + "."
                : "Deficit warning: projected monthly expenses exceed simulated income.";
    }
}
