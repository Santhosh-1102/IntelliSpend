package com.intellispend.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record DocumentUploadRequest(
        @NotBlank(message = "Title is required")
        @Size(max = 180)
        String title,

        @NotBlank(message = "Document type is required")
        @Size(max = 40)
        String documentType,

        @NotBlank(message = "Document content is required")
        String content
) {
}
