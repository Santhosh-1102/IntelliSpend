package com.intellispend.finance.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SavingsGoalRequest(
        @NotBlank(message = "Goal name is required")
        @Size(max = 120, message = "Goal name must not exceed 120 characters")
        String name,

        @NotNull(message = "Target amount is required")
        @DecimalMin(value = "0.01", message = "Target amount must be greater than zero")
        BigDecimal targetAmount,

        @DecimalMin(value = "0.00", message = "Current amount cannot be negative")
        BigDecimal currentAmount,

        @NotNull(message = "Target date is required")
        LocalDate targetDate,

        @DecimalMin(value = "0.00", message = "Monthly contribution cannot be negative")
        BigDecimal monthlyContribution
) {
}
