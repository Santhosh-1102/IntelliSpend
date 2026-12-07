package com.intellispend.ai.service;

import java.util.List;

import com.intellispend.ai.dto.CopilotChatRequest.FinancialContext;

public interface LlmClient {

    record LlmReply(String text, String provider, List<String> highlights) {
    }

    LlmReply generateFinancialAdvice(
            String question,
            FinancialContext context,
            List<String> retrievedSnippets);
}
