package com.intellispend.ai.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NlpTransactionRequest(
        @NotBlank(message = "Text input is required")
        @Size(max = 1000, message = "Input text must not exceed 1000 characters")
        String text
) {
}
