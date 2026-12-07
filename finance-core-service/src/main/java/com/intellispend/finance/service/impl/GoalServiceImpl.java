package com.intellispend.finance.service.impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.intellispend.common.exception.BusinessRuleException;
import com.intellispend.common.exception.ResourceNotFoundException;
import com.intellispend.finance.dto.SavingsGoalRequest;
import com.intellispend.finance.dto.SavingsGoalResponse;
import com.intellispend.finance.entity.SavingsGoal;
import com.intellispend.finance.repository.SavingsGoalRepository;
import com.intellispend.finance.service.GoalService;

@Service
public class GoalServiceImpl implements GoalService {

    private final SavingsGoalRepository goalRepository;

    public GoalServiceImpl(SavingsGoalRepository goalRepository) {
        this.goalRepository = goalRepository;
    }

    @Override
    @Transactional
    public SavingsGoalResponse create(Long userId, SavingsGoalRequest request) {
        SavingsGoal goal = new SavingsGoal();
        goal.setUserId(userId);
        goal.setName(request.name().trim());
        goal.setTargetAmount(request.targetAmount());
        goal.setCurrentAmount(request.currentAmount() != null ? request.currentAmount() : BigDecimal.ZERO);
        goal.setTargetDate(request.targetDate());
        goal.setMonthlyContribution(request.monthlyContribution());
        return toResponse(goalRepository.save(goal));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SavingsGoalResponse> list(Long userId) {
        return goalRepository.findByUserIdOrderByTargetDateAsc(userId)
                .stream()
                .map(GoalServiceImpl::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public SavingsGoalResponse contribute(Long userId, Long goalId, BigDecimal amount) {
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessRuleException("Contribution amount must be greater than zero");
        }
        SavingsGoal goal = goalRepository.findByIdAndUserId(goalId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Savings goal not found with id: " + goalId));
        goal.setCurrentAmount(goal.getCurrentAmount().add(amount));
        return toResponse(goalRepository.save(goal));
    }

    @Override
    @Transactional
    public void delete(Long userId, Long goalId) {
        SavingsGoal goal = goalRepository.findByIdAndUserId(goalId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Savings goal not found with id: " + goalId));
        goalRepository.delete(goal);
    }

    private static SavingsGoalResponse toResponse(SavingsGoal g) {
        BigDecimal remaining = g.getTargetAmount().subtract(g.getCurrentAmount()).max(BigDecimal.ZERO);
        BigDecimal progress = g.getTargetAmount().compareTo(BigDecimal.ZERO) > 0
                ? g.getCurrentAmount().multiply(BigDecimal.valueOf(100))
                        .divide(g.getTargetAmount(), 2, RoundingMode.HALF_UP)
                        .min(BigDecimal.valueOf(100))
                : BigDecimal.ZERO;
        return new SavingsGoalResponse(
                g.getId(),
                g.getUserId(),
                g.getName(),
                g.getTargetAmount(),
                g.getCurrentAmount(),
                remaining,
                progress,
                g.getTargetDate(),
                g.getMonthlyContribution()
        );
    }
}
