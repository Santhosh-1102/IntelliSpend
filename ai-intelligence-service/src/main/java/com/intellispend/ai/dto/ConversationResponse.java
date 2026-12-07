package com.intellispend.ai.dto;

import java.time.Instant;
import java.util.List;

public record ConversationResponse(
        Long id,
        String title,
        Instant updatedAt,
        List<MessageItem> messages
) {
    public record MessageItem(Long id, String role, String content, String providerUsed, Instant createdAt) {
    }
}
