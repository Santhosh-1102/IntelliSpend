package com.intellispend.finance.event;

import com.intellispend.common.event.BudgetThresholdEvent;
import com.intellispend.common.event.TransactionCreatedEvent;

public interface FinanceEventPublisher {

    void publishTransactionCreated(TransactionCreatedEvent event);

    void publishBudgetThreshold(BudgetThresholdEvent event);
}
