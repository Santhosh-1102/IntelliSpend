package com.intellispend.finance.event;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import com.intellispend.common.event.BudgetThresholdEvent;
import com.intellispend.common.event.TransactionCreatedEvent;

@Component
@ConditionalOnProperty(name = "app.kafka.enabled", havingValue = "false", matchIfMissing = true)
public class NoOpFinanceEventPublisher implements FinanceEventPublisher {

    private static final Logger log = LoggerFactory.getLogger(NoOpFinanceEventPublisher.class);

    @Override
    public void publishTransactionCreated(TransactionCreatedEvent event) {
        log.debug("Kafka disabled; skipping TransactionCreatedEvent txId={}", event.transactionId());
    }

    @Override
    public void publishBudgetThreshold(BudgetThresholdEvent event) {
        log.debug("Kafka disabled; skipping BudgetThresholdEvent budgetId={}", event.budgetId());
    }
}
