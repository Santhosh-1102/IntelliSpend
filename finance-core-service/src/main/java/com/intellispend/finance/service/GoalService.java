package com.intellispend.finance.service;

import java.math.BigDecimal;
import java.util.List;

import com.intellispend.finance.dto.SavingsGoalRequest;
import com.intellispend.finance.dto.SavingsGoalResponse;

public interface GoalService {

    SavingsGoalResponse create(Long userId, SavingsGoalRequest request);

    List<SavingsGoalResponse> list(Long userId);

    SavingsGoalResponse contribute(Long userId, Long goalId, BigDecimal amount);

    void delete(Long userId, Long goalId);
}
