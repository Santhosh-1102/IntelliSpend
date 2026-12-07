package com.intellispend.finance.dto;

import java.math.BigDecimal;
import java.time.Instant;

import com.intellispend.common.enums.AccountType;

public record AccountResponse(
        Long id,
        Long userId,
        String name,
        AccountType accountType,
        BigDecimal balance,
        String currency,
        String institution,
        Instant createdAt
) {
}
