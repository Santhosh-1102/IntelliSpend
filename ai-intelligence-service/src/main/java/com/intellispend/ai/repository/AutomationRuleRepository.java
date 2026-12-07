package com.intellispend.ai.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.intellispend.ai.entity.AutomationRule;

public interface AutomationRuleRepository extends JpaRepository<AutomationRule, Long> {

    List<AutomationRule> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<AutomationRule> findByUserIdAndRuleTypeAndEnabledTrue(Long userId, AutomationRule.RuleType ruleType);

    Optional<AutomationRule> findByIdAndUserId(Long id, Long userId);
}
