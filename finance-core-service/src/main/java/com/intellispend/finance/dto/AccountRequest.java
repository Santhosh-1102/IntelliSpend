package com.intellispend.finance.dto;

import java.math.BigDecimal;
import java.time.Instant;

import com.intellispend.common.enums.AccountType;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record AccountRequest(
        @NotBlank(message = "Account name is required")
        @Size(max = 100, message = "Account name must not exceed 100 characters")
        String name,

        @NotNull(message = "Account type is required")
        AccountType accountType,

        BigDecimal initialBalance,

        @Pattern(regexp = "^[A-Z]{3}$", message = "Currency must be a 3-letter ISO code")
        String currency,

        @Size(max = 120, message = "Institution must not exceed 120 characters")
        String institution
) {
}
