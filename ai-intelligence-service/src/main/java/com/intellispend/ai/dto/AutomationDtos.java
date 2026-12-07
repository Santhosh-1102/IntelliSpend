package com.intellispend.ai.dto;

import java.math.BigDecimal;
import java.time.Instant;

import com.intellispend.ai.entity.AutomationRule.RuleType;
import com.intellispend.common.enums.NotificationChannel;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class AutomationDtos {

    private AutomationDtos() {
    }

    public record AutomationRuleRequest(
            @NotBlank(message = "Rule name is required")
            @Size(max = 120)
            String name,

            @NotNull(message = "Rule type is required")
            RuleType ruleType,

            @Size(max = 60)
            String category,

            BigDecimal thresholdValue,

            NotificationChannel channel
    ) {
    }

    public record AutomationRuleResponse(
            Long id,
            String name,
            RuleType ruleType,
            String category,
            BigDecimal thresholdValue,
            NotificationChannel channel,
            boolean enabled,
            Instant createdAt
    ) {
    }

    public record NotificationResponse(
            Long id,
            String title,
            String message,
            String eventType,
            boolean read,
            Instant createdAt
    ) {
    }
}
