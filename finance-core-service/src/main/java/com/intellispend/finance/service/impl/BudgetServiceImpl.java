package com.intellispend.finance.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.intellispend.common.exception.DuplicateResourceException;
import com.intellispend.common.exception.ResourceNotFoundException;
import com.intellispend.finance.dto.BudgetRecommendationRequest;
import com.intellispend.finance.dto.BudgetRecommendationRequest.BudgetRecommendationResponse;
import com.intellispend.finance.dto.BudgetRecommendationRequest.SuggestedCategoryBudget;
import com.intellispend.finance.dto.BudgetRequest;
import com.intellispend.finance.dto.BudgetStatusResponse;
import com.intellispend.finance.entity.Budget;
import com.intellispend.finance.repository.BudgetRepository;
import com.intellispend.finance.repository.TransactionRepository;
import com.intellispend.finance.service.BudgetService;

@Service
public class BudgetServiceImpl implements BudgetService {

    private static final Logger log = LoggerFactory.getLogger(BudgetServiceImpl.class);

    private static final Map<String, BigDecimal> DEFAULT_WEIGHTS = Map.of(
            "RENT", new BigDecimal("0.25"),
            "FOOD", new BigDecimal("0.15"),
            "TRANSPORTATION", new BigDecimal("0.08"),
            "UTILITIES", new BigDecimal("0.07"),
            "SHOPPING", new BigDecimal("0.10"),
            "ENTERTAINMENT", new BigDecimal("0.05"),
            "OTHER", new BigDecimal("0.10")
    );

    private final BudgetRepository budgetRepository;
    private final TransactionRepository transactionRepository;

    public BudgetServiceImpl(BudgetRepository budgetRepository, TransactionRepository transactionRepository) {
        this.budgetRepository = budgetRepository;
        this.transactionRepository = transactionRepository;
    }

    @Override
    @Transactional
    public BudgetStatusResponse create(Long userId, BudgetRequest request) {
        LocalDate normalizedMonth = request.budgetMonth().withDayOfMonth(1);
        String normalizedCategory = request.category().trim().toUpperCase();

        if (budgetRepository.existsByUserIdAndCategoryIgnoreCaseAndBudgetMonth(
                userId, normalizedCategory, normalizedMonth)) {
            throw new DuplicateResourceException(
                    "Budget already exists for category " + normalizedCategory + " in " + normalizedMonth);
        }

        Budget budget = new Budget();
        budget.setUserId(userId);
        budget.setCategory(normalizedCategory);
        budget.setLimitAmount(request.limitAmount());
        budget.setBudgetMonth(normalizedMonth);
        budget.setAlertThresholdPercent(request.alertThresholdPercent() != null ? request.alertThresholdPercent() : 80);
        budget.setDescription(request.description());

        Budget saved = budgetRepository.save(budget);
        log.info("Created budget id={} userId={} category={}", saved.getId(), userId, saved.getCategory());
        return computeStatus(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<BudgetStatusResponse> list(Long userId, LocalDate month) {
        List<Budget> budgets = month != null
                ? budgetRepository.findByUserIdAndBudgetMonthOrderByCategoryAsc(userId, month.withDayOfMonth(1))
                : budgetRepository.findByUserIdOrderByBudgetMonthDescCategoryAsc(userId);
        return budgets.stream().map(this::computeStatus).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public BudgetStatusResponse getById(Long userId, Long budgetId) {
        return computeStatus(findOwnedBudget(userId, budgetId));
    }

    @Override
    @Transactional
    public BudgetStatusResponse update(Long userId, Long budgetId, BudgetRequest request) {
        Budget budget = findOwnedBudget(userId, budgetId);
        budget.setCategory(request.category().trim().toUpperCase());
        budget.setLimitAmount(request.limitAmount());
        budget.setBudgetMonth(request.budgetMonth().withDayOfMonth(1));
        if (request.alertThresholdPercent() != null) {
            budget.setAlertThresholdPercent(request.alertThresholdPercent());
        }
        budget.setDescription(request.description());
        return computeStatus(budgetRepository.save(budget));
    }

    @Override
    @Transactional
    public void delete(Long userId, Long budgetId) {
        Budget budget = findOwnedBudget(userId, budgetId);
        budgetRepository.delete(budget);
        log.info("Deleted budget id={} userId={}", budgetId, userId);
    }

    @Override
    @Transactional(readOnly = true)
    public BudgetRecommendationResponse recommendAllocations(Long userId, BudgetRecommendationRequest request) {
        BigDecimal income = request.monthlyIncome();
        LocalDateTime end = LocalDateTime.now();
        LocalDateTime start = end.minusMonths(3);

        Map<String, BigDecimal> historicalMonthlyAvg = new LinkedHashMap<>();
        for (Object[] row : transactionRepository.sumExpenseGroupedByCategory(userId, start, end)) {
            String cat = row[0].toString().toUpperCase();
            BigDecimal total = (BigDecimal) row[1];
            historicalMonthlyAvg.put(cat, total.divide(BigDecimal.valueOf(3), 2, RoundingMode.HALF_UP));
        }

        BigDecimal savingsTarget = income.multiply(new BigDecimal("0.20")).setScale(2, RoundingMode.HALF_UP);
        List<SuggestedCategoryBudget> allocations = DEFAULT_WEIGHTS.entrySet().stream()
                .map(entry -> {
                    String cat = entry.getKey();
                    BigDecimal baseline = income.multiply(entry.getValue()).setScale(2, RoundingMode.HALF_UP);
                    BigDecimal hist = historicalMonthlyAvg.getOrDefault(cat, BigDecimal.ZERO);
                    BigDecimal suggested = hist.compareTo(BigDecimal.ZERO) > 0
                            ? hist.multiply(new BigDecimal("0.90")).min(baseline.multiply(new BigDecimal("1.15")))
                                    .setScale(2, RoundingMode.HALF_UP)
                            : baseline;
                    String rationale = hist.compareTo(BigDecimal.ZERO) > 0
                            ? "Blended 3-month historical average (" + hist + ") with target savings discipline"
                            : "50/30/20 baseline allocation for " + cat;
                    return new SuggestedCategoryBudget(cat, suggested, hist, rationale);
                })
                .toList();

        return new BudgetRecommendationResponse(
                income,
                savingsTarget,
                allocations,
                "These are AI-informed suggestions based on your income and trailing 3-month spending; adjust freely before saving."
        );
    }

    public BudgetStatusResponse computeStatus(Budget budget) {
        LocalDateTime start = budget.getBudgetMonth().withDayOfMonth(1).atStartOfDay();
        LocalDateTime end = start.plusMonths(1);
        BigDecimal spent = transactionRepository.sumExpenseByUserAndCategoryAndPeriod(
                budget.getUserId(), budget.getCategory(), start, end);

        BigDecimal remaining = budget.getLimitAmount().subtract(spent);
        BigDecimal utilization = budget.getLimitAmount().compareTo(BigDecimal.ZERO) > 0
                ? spent.multiply(BigDecimal.valueOf(100))
                        .divide(budget.getLimitAmount(), 2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;

        boolean thresholdReached = utilization.compareTo(BigDecimal.valueOf(budget.getAlertThresholdPercent())) >= 0;
        boolean exceeded = spent.compareTo(budget.getLimitAmount()) > 0;
        Integer daysUntilExhausted = estimateDaysUntilExhausted(budget, spent, remaining);

        return new BudgetStatusResponse(
                budget.getId(),
                budget.getUserId(),
                budget.getCategory(),
                budget.getBudgetMonth(),
                budget.getLimitAmount(),
                spent,
                remaining,
                utilization,
                budget.getAlertThresholdPercent(),
                thresholdReached,
                exceeded,
                daysUntilExhausted,
                budget.getDescription()
        );
    }

    private Integer estimateDaysUntilExhausted(Budget budget, BigDecimal spent, BigDecimal remaining) {
        if (spent.compareTo(BigDecimal.ZERO) <= 0 || remaining.compareTo(BigDecimal.ZERO) <= 0) {
            return remaining.compareTo(BigDecimal.ZERO) <= 0 ? 0 : null;
        }
        LocalDate today = LocalDate.now();
        int elapsedDays = Math.max(1, today.getMonth() == budget.getBudgetMonth().getMonth()
                && today.getYear() == budget.getBudgetMonth().getYear()
                ? today.getDayOfMonth()
                : budget.getBudgetMonth().lengthOfMonth());
        BigDecimal dailyRate = spent.divide(BigDecimal.valueOf(elapsedDays), 4, RoundingMode.HALF_UP);
        if (dailyRate.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }
        return remaining.divide(dailyRate, 0, RoundingMode.CEILING).intValue();
    }

    private Budget findOwnedBudget(Long userId, Long budgetId) {
        return budgetRepository.findByIdAndUserId(budgetId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found with id: " + budgetId));
    }
}
