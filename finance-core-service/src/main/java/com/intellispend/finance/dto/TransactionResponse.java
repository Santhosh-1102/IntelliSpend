package com.intellispend.finance.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;

import com.intellispend.common.enums.TransactionType;

public record TransactionResponse(
        Long id,
        Long userId,
        Long accountId,
        String accountName,
        Long budgetId,
        TransactionType type,
        BigDecimal amount,
        String category,
        String merchant,
        String description,
        String paymentMethod,
        LocalDateTime occurredAt,
        boolean recurring,
        boolean anomalyFlagged,
        Instant createdAt
) {
}
