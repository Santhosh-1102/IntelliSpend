package com.intellispend.ai.controller;

import java.io.IOException;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.intellispend.ai.dto.DocumentUploadRequest;
import com.intellispend.ai.dto.RagDtos.DocumentResponse;
import com.intellispend.ai.dto.RagDtos.RagAskRequest;
import com.intellispend.ai.dto.RagDtos.RagAskResponse;
import com.intellispend.ai.service.RagKnowledgeService;
import com.intellispend.common.exception.BusinessRuleException;
import com.intellispend.common.security.SecurityUtils;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/documents")
@Tag(name = "Financial Knowledge Base (RAG)", description = "User-isolated document indexing and Q&A")
public class DocumentRagController {

    private final RagKnowledgeService ragService;

    public DocumentRagController(RagKnowledgeService ragService) {
        this.ragService = ragService;
    }

    @PostMapping
    @Operation(summary = "Index a text financial document into the user's private RAG knowledge base")
    public ResponseEntity<DocumentResponse> uploadText(@Valid @RequestBody DocumentUploadRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ragService.indexTextDocument(SecurityUtils.currentUserId(), request));
    }

    @PostMapping(value = "/pdf", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Index a PDF bill or statement into the user's private RAG knowledge base")
    public ResponseEntity<DocumentResponse> uploadPdf(
            @RequestParam("title") String title,
            @RequestParam(value = "documentType", defaultValue = "STATEMENT") String documentType,
            @RequestParam("file") MultipartFile file) {
        try {
            return ResponseEntity.status(HttpStatus.CREATED)
                    .body(ragService.indexPdfDocument(SecurityUtils.currentUserId(), title, documentType, file.getBytes()));
        } catch (IOException ex) {
            throw new BusinessRuleException("Failed to read uploaded PDF");
        }
    }

    @GetMapping
    @Operation(summary = "List user's indexed financial documents")
    public ResponseEntity<List<DocumentResponse>> list() {
        return ResponseEntity.ok(ragService.listDocuments(SecurityUtils.currentUserId()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an indexed document")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        ragService.deleteDocument(SecurityUtils.currentUserId(), id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/ask")
    @Operation(summary = "Ask a question over the authenticated user's uploaded documents")
    public ResponseEntity<RagAskResponse> ask(@Valid @RequestBody RagAskRequest request) {
        return ResponseEntity.ok(ragService.ask(SecurityUtils.currentUserId(), request.question()));
    }
}
