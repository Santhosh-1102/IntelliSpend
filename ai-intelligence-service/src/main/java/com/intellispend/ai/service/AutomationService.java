package com.intellispend.ai.service;

import java.util.List;

import com.intellispend.ai.dto.AutomationDtos.AutomationRuleRequest;
import com.intellispend.ai.dto.AutomationDtos.AutomationRuleResponse;
import com.intellispend.ai.dto.AutomationDtos.NotificationResponse;
import com.intellispend.common.event.AnomalyDetectedEvent;
import com.intellispend.common.event.BudgetThresholdEvent;

public interface AutomationService {

    AutomationRuleResponse createRule(Long userId, AutomationRuleRequest request);

    List<AutomationRuleResponse> listRules(Long userId);

    void deleteRule(Long userId, Long ruleId);

    List<NotificationResponse> listNotifications(Long userId);

    NotificationResponse markRead(Long userId, Long notificationId);

    void handleBudgetThresholdEvent(BudgetThresholdEvent event);

    void handleAnomalyEvent(AnomalyDetectedEvent event);
}
