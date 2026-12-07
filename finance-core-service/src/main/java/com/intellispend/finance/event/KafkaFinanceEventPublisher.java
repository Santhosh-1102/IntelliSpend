package com.intellispend.finance.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import com.intellispend.common.event.BudgetThresholdEvent;
import com.intellispend.common.event.KafkaTopics;
import com.intellispend.common.event.TransactionCreatedEvent;

@Component
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "true")
public class KafkaFinanceEventPublisher implements FinanceEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(KafkaFinanceEventPublisher.class);

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public KafkaFinanceEventPublisher(KafkaTemplate<String, Object> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    @Override
    public void publishTransactionCreated(TransactionCreatedEvent event) {
        kafkaTemplate.send(KafkaTopics.TRANSACTION_CREATED, String.valueOf(event.userId()), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.warn("Failed to publish TransactionCreatedEvent txId={}: {}", event.transactionId(), ex.getMessage());
                    }
                });
    }

    @Override
    public void publishBudgetThreshold(BudgetThresholdEvent event) {
        kafkaTemplate.send(KafkaTopics.BUDGET_THRESHOLD, String.valueOf(event.userId()), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.warn("Failed to publish BudgetThresholdEvent budgetId={}: {}", event.budgetId(), ex.getMessage());
                    }
                });
    }
}
