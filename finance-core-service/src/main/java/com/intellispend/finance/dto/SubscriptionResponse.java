package com.intellispend.finance.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record SubscriptionResponse(
        Long id,
        Long userId,
        String merchant,
        String category,
        BigDecimal amount,
        BigDecimal previousAmount,
        int billingCycleDays,
        LocalDate nextRenewalDate,
        boolean priceIncreaseDetected,
        boolean active
) {
}
