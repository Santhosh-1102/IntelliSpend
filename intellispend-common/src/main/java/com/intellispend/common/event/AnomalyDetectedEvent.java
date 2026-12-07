package com.intellispend.common.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import com.intellispend.common.enums.AnomalySeverity;

public record AnomalyDetectedEvent(
        Long transactionId,
        Long userId,
        BigDecimal amount,
        String category,
        String merchant,
        double anomalyScore,
        AnomalySeverity severity,
        List<String> reasons,
        Instant publishedAt
) {
}
