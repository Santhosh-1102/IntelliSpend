package com.intellispend.ai.service.impl;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.intellispend.ai.dto.DocumentUploadRequest;
import com.intellispend.ai.dto.RagDtos.DocumentResponse;
import com.intellispend.ai.dto.RagDtos.RagAskResponse;
import com.intellispend.ai.dto.RagDtos.RetrievedSnippet;
import com.intellispend.ai.entity.DocumentChunk;
import com.intellispend.ai.entity.FinancialDocument;
import com.intellispend.ai.repository.DocumentChunkRepository;
import com.intellispend.ai.repository.FinancialDocumentRepository;
import com.intellispend.ai.service.LlmClient;
import com.intellispend.ai.service.RagKnowledgeService;
import com.intellispend.common.exception.BusinessRuleException;
import com.intellispend.common.exception.ResourceNotFoundException;

@Service
public class RagKnowledgeServiceImpl implements RagKnowledgeService {

    private static final int CHUNK_SIZE = 450;
    private static final int CHUNK_OVERLAP = 80;

    private final FinancialDocumentRepository documentRepository;
    private final DocumentChunkRepository chunkRepository;
    private final LlmClient llmClient;

    public RagKnowledgeServiceImpl(
            FinancialDocumentRepository documentRepository,
            DocumentChunkRepository chunkRepository,
            LlmClient llmClient) {
        this.documentRepository = documentRepository;
        this.chunkRepository = chunkRepository;
        this.llmClient = llmClient;
    }

    @Override
    @Transactional
    public DocumentResponse indexTextDocument(Long userId, DocumentUploadRequest request) {
        List<String> chunks = splitIntoChunks(request.content());
        FinancialDocument doc = new FinancialDocument();
        doc.setUserId(userId);
        doc.setTitle(request.title().trim());
        doc.setDocumentType(request.documentType().trim().toUpperCase());
        doc.setChunkCount(chunks.size());

        for (int i = 0; i < chunks.size(); i++) {
            DocumentChunk chunk = new DocumentChunk();
            chunk.setUserId(userId);
            chunk.setDocument(doc);
            chunk.setChunkIndex(i);
            chunk.setContent(chunks.get(i));
            doc.getChunks().add(chunk);
        }

        FinancialDocument saved = documentRepository.save(doc);
        return toResponse(saved);
    }

    @Override
    @Transactional
    public DocumentResponse indexPdfDocument(Long userId, String title, String documentType, byte[] pdfBytes) {
        try (PDDocument pdf = Loader.loadPDF(pdfBytes)) {
            String text = new PDFTextStripper().getText(pdf);
            if (text == null || text.isBlank()) {
                throw new BusinessRuleException("Uploaded PDF contains no extractable text");
            }
            return indexTextDocument(userId, new DocumentUploadRequest(title, documentType, text));
        } catch (IOException ex) {
            throw new BusinessRuleException("Unable to process PDF file: " + ex.getMessage());
        }
    }

    @Override
    @Transactional(readOnly = true)
    public List<DocumentResponse> listDocuments(Long userId) {
        return documentRepository.findByUserIdOrderByCreatedAtDesc(userId)
                .stream()
                .map(RagKnowledgeServiceImpl::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public void deleteDocument(Long userId, Long documentId) {
        FinancialDocument doc = documentRepository.findByIdAndUserId(documentId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Document not found with id: " + documentId));
        documentRepository.delete(doc);
    }

    @Override
    @Transactional(readOnly = true)
    public List<RetrievedSnippet> retrieveRelevantChunks(Long userId, String query, int topK) {
        // Strict tenant isolation: only chunks belonging to userId are queried
        List<DocumentChunk> userChunks = chunkRepository.findByUserIdOrderByIdAsc(userId);
        if (userChunks.isEmpty()) {
            return List.of();
        }
        Map<String, Double> queryVec = termFrequency(query);

        record Scored(DocumentChunk chunk, double score) {
        }

        return userChunks.stream()
                .map(c -> new Scored(c, cosineSimilarity(queryVec, termFrequency(c.getContent()))))
                .filter(s -> s.score() > 0.0)
                .sorted(Comparator.comparingDouble(Scored::score).reversed())
                .limit(topK)
                .map(s -> new RetrievedSnippet(
                        s.chunk().getDocument().getId(),
                        s.chunk().getDocument().getTitle(),
                        s.chunk().getContent(),
                        Math.round(s.score() * 1000.0) / 1000.0
                ))
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public RagAskResponse ask(Long userId, String question) {
        List<RetrievedSnippet> sources = retrieveRelevantChunks(userId, question, 3);
        if (sources.isEmpty()) {
            return new RagAskResponse(
                    "No matching information was found in your uploaded financial documents.",
                    "RAG_NO_MATCH",
                    List.of()
            );
        }
        List<String> snippets = sources.stream().map(RetrievedSnippet::snippet).toList();
        LlmClient.LlmReply reply = llmClient.generateFinancialAdvice(question, null, snippets);
        return new RagAskResponse(reply.text(), reply.provider(), sources);
    }

    private List<String> splitIntoChunks(String text) {
        String normalized = text.replaceAll("\\s+", " ").trim();
        if (normalized.isEmpty()) {
            return List.of();
        }
        List<String> chunks = new ArrayList<>();
        int start = 0;
        while (start < normalized.length()) {
            int end = Math.min(normalized.length(), start + CHUNK_SIZE);
            chunks.add(normalized.substring(start, end));
            if (end == normalized.length()) {
                break;
            }
            start = Math.max(0, end - CHUNK_OVERLAP);
        }
        return chunks;
    }

    private Map<String, Double> termFrequency(String text) {
        Set<String> stopWords = Set.of("the", "and", "for", "with", "from", "this", "that", "are", "was");
        Map<String, Double> tf = new HashMap<>();
        Arrays.stream(text.toLowerCase().split("[^a-z0-9]+"))
                .filter(tok -> tok.length() >= 2 && !stopWords.contains(tok))
                .forEach(tok -> tf.merge(tok, 1.0, Double::sum));
        return tf;
    }

    private double cosineSimilarity(Map<String, Double> a, Map<String, Double> b) {
        if (a.isEmpty() || b.isEmpty()) {
            return 0.0;
        }
        double dot = 0.0;
        for (Map.Entry<String, Double> e : a.entrySet()) {
            Double bVal = b.get(e.getKey());
            if (bVal != null) {
                dot += e.getValue() * bVal;
            }
        }
        double normA = Math.sqrt(a.values().stream().mapToDouble(v -> v * v).sum());
        double normB = Math.sqrt(b.values().stream().mapToDouble(v -> v * v).sum());
        return (normA == 0.0 || normB == 0.0) ? 0.0 : dot / (normA * normB);
    }

    private static DocumentResponse toResponse(FinancialDocument d) {
        return new DocumentResponse(d.getId(), d.getTitle(), d.getDocumentType(), d.getChunkCount(), d.getCreatedAt());
    }
}
