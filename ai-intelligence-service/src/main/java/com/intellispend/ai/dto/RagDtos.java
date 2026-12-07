package com.intellispend.ai.dto;

import java.time.Instant;
import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class RagDtos {

    private RagDtos() {
    }

    public record DocumentResponse(
            Long id,
            String title,
            String documentType,
            int chunkCount,
            Instant createdAt
    ) {
    }

    public record RagAskRequest(
            @NotBlank(message = "Question is required")
            @Size(max = 1000)
            String question
    ) {
    }

    public record RetrievedSnippet(Long documentId, String documentTitle, String snippet, double score) {
    }

    public record RagAskResponse(
            String answer,
            String providerUsed,
            List<RetrievedSnippet> sources
    ) {
    }
}
