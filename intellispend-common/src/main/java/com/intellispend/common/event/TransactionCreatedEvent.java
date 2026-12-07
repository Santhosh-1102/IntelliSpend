package com.intellispend.common.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;

import com.intellispend.common.enums.TransactionType;

public record TransactionCreatedEvent(
        Long transactionId,
        Long userId,
        Long accountId,
        BigDecimal amount,
        TransactionType type,
        String category,
        String merchant,
        String description,
        String paymentMethod,
        LocalDateTime occurredAt,
        Instant publishedAt
) {
}
