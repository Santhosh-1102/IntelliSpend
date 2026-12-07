package com.intellispend.auth.dto;

import java.math.BigDecimal;
import java.time.Instant;

import com.intellispend.common.enums.Role;

public record UserResponse(
        Long id,
        String email,
        String name,
        Role role,
        BigDecimal monthlyIncome,
        String currency,
        boolean active,
        Instant createdAt
) {
}
