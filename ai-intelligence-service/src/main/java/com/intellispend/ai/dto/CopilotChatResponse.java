package com.intellispend.ai.dto;

import java.util.List;

public record CopilotChatResponse(
        Long conversationId,
        String answer,
        String providerUsed,
        List<String> reasoningHighlights,
        List<String> documentCitations
) {
}
