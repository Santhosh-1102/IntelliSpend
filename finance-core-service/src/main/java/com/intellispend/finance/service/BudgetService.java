package com.intellispend.finance.service;

import java.time.LocalDate;
import java.util.List;

import com.intellispend.finance.dto.BudgetRecommendationRequest;
import com.intellispend.finance.dto.BudgetRecommendationRequest.BudgetRecommendationResponse;
import com.intellispend.finance.dto.BudgetRequest;
import com.intellispend.finance.dto.BudgetStatusResponse;

public interface BudgetService {

    BudgetStatusResponse create(Long userId, BudgetRequest request);

    List<BudgetStatusResponse> list(Long userId, LocalDate month);

    BudgetStatusResponse getById(Long userId, Long budgetId);

    BudgetStatusResponse update(Long userId, Long budgetId, BudgetRequest request);

    void delete(Long userId, Long budgetId);

    BudgetRecommendationResponse recommendAllocations(Long userId, BudgetRecommendationRequest request);
}
