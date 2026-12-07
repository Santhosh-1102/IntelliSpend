package com.intellispend.finance.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.intellispend.finance.entity.SavingsGoal;

public interface SavingsGoalRepository extends JpaRepository<SavingsGoal, Long> {

    List<SavingsGoal> findByUserIdOrderByTargetDateAsc(Long userId);

    Optional<SavingsGoal> findByIdAndUserId(Long id, Long userId);
}
