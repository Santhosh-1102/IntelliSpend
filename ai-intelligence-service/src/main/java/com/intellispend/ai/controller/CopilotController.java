package com.intellispend.ai.controller;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.intellispend.ai.dto.ConversationResponse;
import com.intellispend.ai.dto.CopilotChatRequest;
import com.intellispend.ai.dto.CopilotChatResponse;
import com.intellispend.ai.service.CopilotService;
import com.intellispend.common.security.SecurityUtils;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/ai/copilot")
@Tag(name = "AI Financial Copilot", description = "Conversational financial Q&A, affordability reasoning, and history")
public class CopilotController {

    private final CopilotService copilotService;

    public CopilotController(CopilotService copilotService) {
        this.copilotService = copilotService;
    }

    @PostMapping("/chat")
    @Operation(summary = "Ask the AI Financial Copilot a question")
    public ResponseEntity<CopilotChatResponse> chat(@Valid @RequestBody CopilotChatRequest request) {
        return ResponseEntity.ok(copilotService.chat(SecurityUtils.currentUserId(), request));
    }

    @GetMapping("/conversations")
    @Operation(summary = "List user AI Copilot conversation history")
    public ResponseEntity<List<ConversationResponse>> conversations() {
        return ResponseEntity.ok(copilotService.listConversations(SecurityUtils.currentUserId()));
    }
}
