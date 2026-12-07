package com.intellispend.finance.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.intellispend.finance.entity.Budget;

public interface BudgetRepository extends JpaRepository<Budget, Long> {

    List<Budget> findByUserIdAndBudgetMonthOrderByCategoryAsc(Long userId, LocalDate budgetMonth);

    List<Budget> findByUserIdOrderByBudgetMonthDescCategoryAsc(Long userId);

    Optional<Budget> findByIdAndUserId(Long id, Long userId);

    Optional<Budget> findByUserIdAndCategoryIgnoreCaseAndBudgetMonth(
            Long userId, String category, LocalDate budgetMonth);

    boolean existsByUserIdAndCategoryIgnoreCaseAndBudgetMonth(
            Long userId, String category, LocalDate budgetMonth);
}
