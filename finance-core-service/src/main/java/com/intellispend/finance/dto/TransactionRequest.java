package com.intellispend.finance.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.intellispend.common.enums.TransactionType;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TransactionRequest(
        @NotNull(message = "Account ID is required")
        Long accountId,

        Long budgetId,

        @NotNull(message = "Transaction type is required")
        TransactionType type,

        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Amount must be greater than zero")
        BigDecimal amount,

        @NotBlank(message = "Category is required")
        @Size(max = 60, message = "Category must not exceed 60 characters")
        String category,

        @Size(max = 120, message = "Merchant must not exceed 120 characters")
        String merchant,

        @NotBlank(message = "Description is required")
        @Size(max = 255, message = "Description must not exceed 255 characters")
        String description,

        @Size(max = 50, message = "Payment method must not exceed 50 characters")
        String paymentMethod,

        LocalDateTime occurredAt,

        boolean recurring
) {
}
