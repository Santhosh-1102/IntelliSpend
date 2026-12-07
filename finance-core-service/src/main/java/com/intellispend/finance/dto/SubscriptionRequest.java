package com.intellispend.finance.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SubscriptionRequest(
        @NotBlank(message = "Merchant is required")
        @Size(max = 120)
        String merchant,

        @NotBlank(message = "Category is required")
        @Size(max = 60)
        String category,

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
        BigDecimal amount,

        @Min(value = 1, message = "Billing cycle days must be at least 1")
        Integer billingCycleDays,

        @NotNull(message = "Next renewal date is required")
        LocalDate nextRenewalDate
) {
}
