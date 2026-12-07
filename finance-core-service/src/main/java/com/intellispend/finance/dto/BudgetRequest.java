package com.intellispend.finance.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record BudgetRequest(
        @NotBlank(message = "Category is required")
        @Size(max = 60, message = "Category must not exceed 60 characters")
        String category,

        @NotNull(message = "Budget limit amount is required")
        @DecimalMin(value = "0.01", message = "Budget limit must be greater than zero")
        BigDecimal limitAmount,

        @NotNull(message = "Budget month is required")
        LocalDate budgetMonth,

        @Min(value = 1, message = "Alert threshold must be at least 1%")
        @Max(value = 100, message = "Alert threshold cannot exceed 100%")
        Integer alertThresholdPercent,

        @Size(max = 250, message = "Description must not exceed 250 characters")
        String description
) {
}
