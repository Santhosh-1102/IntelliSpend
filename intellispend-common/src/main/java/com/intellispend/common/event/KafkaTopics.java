package com.intellispend.common.event;

public final class KafkaTopics {
    public static final String TRANSACTION_CREATED = "intellispend.transaction.created";
    public static final String BUDGET_THRESHOLD = "intellispend.budget.threshold";
    public static final String ANOMALY_DETECTED = "intellispend.anomaly.detected";

    private KafkaTopics() {
    }
}
