package com.intellispend.finance.service.impl;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.intellispend.common.exception.DuplicateResourceException;
import com.intellispend.finance.dto.BudgetRecommendationRequest;
import com.intellispend.finance.dto.BudgetRequest;
import com.intellispend.finance.dto.BudgetStatusResponse;
import com.intellispend.finance.entity.Budget;
import com.intellispend.finance.repository.BudgetRepository;
import com.intellispend.finance.repository.TransactionRepository;

@ExtendWith(MockitoExtension.class)
class BudgetServiceImplTest {

    @Mock
    private BudgetRepository budgetRepository;
    @Mock
    private TransactionRepository transactionRepository;

    private BudgetServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new BudgetServiceImpl(budgetRepository, transactionRepository);
    }

    @Test
    void createComputesUtilizationAndThresholdFlags() {
        when(budgetRepository.existsByUserIdAndCategoryIgnoreCaseAndBudgetMonth(
                10L, "FOOD", LocalDate.of(2026, 12, 1))).thenReturn(false);
        when(budgetRepository.save(any(Budget.class))).thenAnswer(inv -> {
            Budget b = inv.getArgument(0);
            b.setId(3L);
            return b;
        });
        when(transactionRepository.sumExpenseByUserAndCategoryAndPeriod(any(), any(), any(), any()))
                .thenReturn(new BigDecimal("4200.00"));

        BudgetStatusResponse status = service.create(10L, new BudgetRequest(
                "food", new BigDecimal("5000.00"), LocalDate.of(2026, 12, 15), 80, "Monthly food"));

        assertThat(status.utilizationPercent()).isEqualByComparingTo("84.00");
        assertThat(status.thresholdReached()).isTrue();
        assertThat(status.exceeded()).isFalse();
        assertThat(status.remainingAmount()).isEqualByComparingTo("800.00");
    }

    @Test
    void createThrowsOnDuplicateCategoryAndMonth() {
        when(budgetRepository.existsByUserIdAndCategoryIgnoreCaseAndBudgetMonth(
                10L, "FOOD", LocalDate.of(2026, 12, 1))).thenReturn(true);

        assertThatThrownBy(() -> service.create(10L, new BudgetRequest(
                "FOOD", new BigDecimal("5000.00"), LocalDate.of(2026, 12, 1), 80, null)))
                .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void recommendsSuggestedAllocationsFromIncome() {
        when(transactionRepository.sumExpenseGroupedByCategory(any(), any(), any()))
                .thenReturn(List.<Object[]>of(new Object[]{"FOOD", new BigDecimal("12000.00")}));

        var response = service.recommendAllocations(10L, new BudgetRecommendationRequest(new BigDecimal("45000.00")));

        assertThat(response.recommendedSavings()).isEqualByComparingTo("9000.00");
        assertThat(response.allocations()).isNotEmpty();
    }
}
