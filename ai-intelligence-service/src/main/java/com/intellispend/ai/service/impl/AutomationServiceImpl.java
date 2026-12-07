package com.intellispend.ai.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.intellispend.ai.dto.AutomationDtos.AutomationRuleRequest;
import com.intellispend.ai.dto.AutomationDtos.AutomationRuleResponse;
import com.intellispend.ai.dto.AutomationDtos.NotificationResponse;
import com.intellispend.ai.entity.AutomationRule;
import com.intellispend.ai.entity.NotificationRecord;
import com.intellispend.ai.repository.AutomationRuleRepository;
import com.intellispend.ai.repository.NotificationRecordRepository;
import com.intellispend.ai.service.AutomationService;
import com.intellispend.common.enums.NotificationChannel;
import com.intellispend.common.event.AnomalyDetectedEvent;
import com.intellispend.common.event.BudgetThresholdEvent;
import com.intellispend.common.exception.ResourceNotFoundException;

@Service
public class AutomationServiceImpl implements AutomationService {

    private final AutomationRuleRepository ruleRepository;
    private final NotificationRecordRepository notificationRepository;

    public AutomationServiceImpl(
            AutomationRuleRepository ruleRepository,
            NotificationRecordRepository notificationRepository) {
        this.ruleRepository = ruleRepository;
        this.notificationRepository = notificationRepository;
    }

    @Override
    @Transactional
    public AutomationRuleResponse createRule(Long userId, AutomationRuleRequest request) {
        AutomationRule rule = new AutomationRule();
        rule.setUserId(userId);
        rule.setName(request.name().trim());
        rule.setRuleType(request.ruleType());
        rule.setCategory(request.category() != null ? request.category().trim().toUpperCase() : null);
        rule.setThresholdValue(request.thresholdValue());
        rule.setChannel(request.channel() != null ? request.channel() : NotificationChannel.IN_APP);
        rule.setEnabled(true);
        return toRuleResponse(ruleRepository.save(rule));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AutomationRuleResponse> listRules(Long userId) {
        return ruleRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(AutomationServiceImpl::toRuleResponse)
                .toList();
    }

    @Override
    @Transactional
    public void deleteRule(Long userId, Long ruleId) {
        AutomationRule rule = ruleRepository.findByIdAndUserId(ruleId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Automation rule not found with id: " + ruleId));
        ruleRepository.delete(rule);
    }

    @Override
    @Transactional(readOnly = true)
    public List<NotificationResponse> listNotifications(Long userId) {
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(AutomationServiceImpl::toNotificationResponse)
                .toList();
    }

    @Override
    @Transactional
    public NotificationResponse markRead(Long userId, Long notificationId) {
        NotificationRecord notif = notificationRepository.findByIdAndUserId(notificationId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found with id: " + notificationId));
        notif.setReadFlag(true);
        return toNotificationResponse(notificationRepository.save(notif));
    }

    @Override
    @Transactional
    public void handleBudgetThresholdEvent(BudgetThresholdEvent event) {
        List<AutomationRule> rules = ruleRepository.findByUserIdAndRuleTypeAndEnabledTrue(
                event.userId(), AutomationRule.RuleType.BUDGET_THRESHOLD);

        boolean matches = rules.isEmpty() || rules.stream().anyMatch(rule ->
                (rule.getCategory() == null || rule.getCategory().equalsIgnoreCase(event.category()))
                        && (rule.getThresholdValue() == null
                                || event.utilizationPercent().compareTo(rule.getThresholdValue()) >= 0));
        if (!matches) {
            return;
        }
        NotificationRecord notif = new NotificationRecord();
        notif.setUserId(event.userId());
        notif.setTitle("Budget Alert: " + event.category());
        notif.setMessage("Spending in " + event.category() + " reached " + event.utilizationPercent()
                + "% (" + event.spentAmount() + " of " + event.budgetLimit() + ").");
        notif.setEventType("BUDGET_THRESHOLD");
        notificationRepository.save(notif);
    }

    @Override
    @Transactional
    public void handleAnomalyEvent(AnomalyDetectedEvent event) {
        NotificationRecord notif = new NotificationRecord();
        notif.setUserId(event.userId());
        notif.setTitle("Unusual Spending Alert (" + event.severity() + ")");
        notif.setMessage("Transaction of " + event.amount() + " at "
                + (event.merchant() != null ? event.merchant() : event.category())
                + " flagged for review: " + String.join("; ", event.reasons()));
        notif.setEventType("ANOMALY_ALERT");
        notificationRepository.save(notif);
    }

    private static AutomationRuleResponse toRuleResponse(AutomationRule r) {
        return new AutomationRuleResponse(
                r.getId(),
                r.getName(),
                r.getRuleType(),
                r.getCategory(),
                r.getThresholdValue(),
                r.getChannel(),
                r.isEnabled(),
                r.getCreatedAt()
        );
    }

    private static NotificationResponse toNotificationResponse(NotificationRecord n) {
        return new NotificationResponse(
                n.getId(),
                n.getTitle(),
                n.getMessage(),
                n.getEventType(),
                n.isReadFlag(),
                n.getCreatedAt()
        );
    }
}
