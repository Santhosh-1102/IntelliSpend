package com.intellispend.ai.service;

import java.util.List;

import com.intellispend.ai.dto.DocumentUploadRequest;
import com.intellispend.ai.dto.RagDtos.DocumentResponse;
import com.intellispend.ai.dto.RagDtos.RagAskResponse;
import com.intellispend.ai.dto.RagDtos.RetrievedSnippet;

public interface RagKnowledgeService {

    DocumentResponse indexTextDocument(Long userId, DocumentUploadRequest request);

    DocumentResponse indexPdfDocument(Long userId, String title, String documentType, byte[] pdfBytes);

    List<DocumentResponse> listDocuments(Long userId);

    void deleteDocument(Long userId, Long documentId);

    List<RetrievedSnippet> retrieveRelevantChunks(Long userId, String query, int topK);

    RagAskResponse ask(Long userId, String question);
}
