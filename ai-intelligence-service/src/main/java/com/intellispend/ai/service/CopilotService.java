package com.intellispend.ai.service;

import java.util.List;

import com.intellispend.ai.dto.ConversationResponse;
import com.intellispend.ai.dto.CopilotChatRequest;
import com.intellispend.ai.dto.CopilotChatResponse;

public interface CopilotService {

    CopilotChatResponse chat(Long userId, CopilotChatRequest request);

    List<ConversationResponse> listConversations(Long userId);
}
