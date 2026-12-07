package com.intellispend.ai.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import com.intellispend.common.enums.TransactionType;

public record ExtractedTransactionDto(
        BigDecimal amount,
        TransactionType type,
        String category,
        String merchant,
        String description,
        String paymentMethod,
        LocalDate occurredDate,
        double confidence,
        boolean requiresConfirmation
) {
}
