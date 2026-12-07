package com.intellispend.ai.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import com.intellispend.ai.service.AutomationService;
import com.intellispend.common.event.AnomalyDetectedEvent;
import com.intellispend.common.event.BudgetThresholdEvent;
import com.intellispend.common.event.KafkaTopics;
import com.intellispend.common.event.TransactionCreatedEvent;

@Component
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "true")
public class FinanceEventConsumer {

    private static final Logger log = LoggerFactory.getLogger(FinanceEventConsumer.class);

    private final AutomationService automationService;

    public FinanceEventConsumer(AutomationService automationService) {
        this.automationService = automationService;
    }

    @KafkaListener(topics = KafkaTopics.BUDGET_THRESHOLD, groupId = "ai-intelligence-group")
    public void onBudgetThreshold(BudgetThresholdEvent event) {
        log.info("Received BudgetThresholdEvent userId={} category={}", event.userId(), event.category());
        automationService.handleBudgetThresholdEvent(event);
    }

    @KafkaListener(topics = KafkaTopics.ANOMALY_DETECTED, groupId = "ai-intelligence-group")
    public void onAnomalyDetected(AnomalyDetectedEvent event) {
        log.info("Received AnomalyDetectedEvent userId={} txId={}", event.userId(), event.transactionId());
        automationService.handleAnomalyEvent(event);
    }

    @KafkaListener(topics = KafkaTopics.TRANSACTION_CREATED, groupId = "ai-intelligence-group")
    public void onTransactionCreated(TransactionCreatedEvent event) {
        log.debug("Observed TransactionCreatedEvent userId={} txId={}", event.userId(), event.transactionId());
    }
}
