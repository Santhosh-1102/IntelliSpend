package com.intellispend.ai.service.impl;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.intellispend.ai.dto.ConversationResponse;
import com.intellispend.ai.dto.ConversationResponse.MessageItem;
import com.intellispend.ai.dto.CopilotChatRequest;
import com.intellispend.ai.dto.CopilotChatResponse;
import com.intellispend.ai.dto.RagDtos.RetrievedSnippet;
import com.intellispend.ai.entity.AiConversation;
import com.intellispend.ai.entity.AiMessage;
import com.intellispend.ai.repository.AiConversationRepository;
import com.intellispend.ai.service.CopilotService;
import com.intellispend.ai.service.LlmClient;
import com.intellispend.ai.service.RagKnowledgeService;
import com.intellispend.common.exception.ResourceNotFoundException;

@Service
public class CopilotServiceImpl implements CopilotService {

    private final AiConversationRepository conversationRepository;
    private final RagKnowledgeService ragKnowledgeService;
    private final LlmClient llmClient;

    public CopilotServiceImpl(
            AiConversationRepository conversationRepository,
            RagKnowledgeService ragKnowledgeService,
            LlmClient llmClient) {
        this.conversationRepository = conversationRepository;
        this.ragKnowledgeService = ragKnowledgeService;
        this.llmClient = llmClient;
    }

    @Override
    @Transactional
    public CopilotChatResponse chat(Long userId, CopilotChatRequest request) {
        AiConversation conversation = request.conversationId() != null
                ? conversationRepository.findByIdAndUserId(request.conversationId(), userId)
                        .orElseThrow(() -> new ResourceNotFoundException("Conversation not found: " + request.conversationId()))
                : createConversation(userId, request.question());

        AiMessage userMsg = new AiMessage();
        userMsg.setConversation(conversation);
        userMsg.setRole("USER");
        userMsg.setContent(request.question().trim());
        conversation.getMessages().add(userMsg);

        List<RetrievedSnippet> snippets = ragKnowledgeService.retrieveRelevantChunks(userId, request.question(), 3);
        List<String> snippetTexts = snippets.stream().map(RetrievedSnippet::snippet).toList();
        LlmClient.LlmReply reply = llmClient.generateFinancialAdvice(
                request.question(), request.financialContext(), snippetTexts);

        AiMessage assistantMsg = new AiMessage();
        assistantMsg.setConversation(conversation);
        assistantMsg.setRole("ASSISTANT");
        assistantMsg.setContent(reply.text());
        assistantMsg.setProviderUsed(reply.provider());
        conversation.getMessages().add(assistantMsg);

        AiConversation saved = conversationRepository.save(conversation);
        List<String> citations = snippets.stream().map(RetrievedSnippet::documentTitle).distinct().toList();

        return new CopilotChatResponse(
                saved.getId(),
                reply.text(),
                reply.provider(),
                reply.highlights(),
                citations
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<ConversationResponse> listConversations(Long userId) {
        return conversationRepository.findByUserIdOrderByUpdatedAtDesc(userId).stream()
                .map(c -> new ConversationResponse(
                        c.getId(),
                        c.getTitle(),
                        c.getUpdatedAt(),
                        c.getMessages().stream()
                                .map(m -> new MessageItem(
                                        m.getId(), m.getRole(), m.getContent(), m.getProviderUsed(), m.getCreatedAt()))
                                .toList()
                ))
                .toList();
    }

    private AiConversation createConversation(Long userId, String question) {
        AiConversation conv = new AiConversation();
        conv.setUserId(userId);
        String trimmed = question.trim();
        conv.setTitle(trimmed.length() > 80 ? trimmed.substring(0, 80) : trimmed);
        return conv;
    }
}
