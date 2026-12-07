package com.intellispend.ai.controller;

import java.io.IOException;
import java.util.List;
import java.util.Map;

import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.intellispend.ai.dto.ExtractedTransactionDto;
import com.intellispend.ai.dto.NlpTransactionRequest;
import com.intellispend.ai.service.MlIntelligenceClient;
import com.intellispend.ai.service.TransactionExtractionService;
import com.intellispend.common.exception.BusinessRuleException;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/ai/transactions")
@Tag(name = "Intelligent Transaction Processing", description = "NLP, CSV, PDF extraction and ML anomaly/forecast hooks")
public class TransactionAiController {

    private final TransactionExtractionService extractionService;
    private final MlIntelligenceClient mlClient;

    public TransactionAiController(
            TransactionExtractionService extractionService,
            MlIntelligenceClient mlClient) {
        this.extractionService = extractionService;
        this.mlClient = mlClient;
    }

    @PostMapping("/extract-text")
    @Operation(summary = "Extract structured transaction fields from natural language text")
    public ResponseEntity<ExtractedTransactionDto> extractText(@Valid @RequestBody NlpTransactionRequest request) {
        return ResponseEntity.ok(extractionService.extractFromText(request.text()));
    }

    @PostMapping(value = "/extract-csv", consumes = MediaType.TEXT_PLAIN_VALUE)
    @Operation(summary = "Parse bank statement CSV text into candidate transactions")
    public ResponseEntity<List<ExtractedTransactionDto>> extractCsv(@RequestBody String csvContent) {
        return ResponseEntity.ok(extractionService.extractFromCsv(csvContent));
    }

    @PostMapping(value = "/extract-pdf", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Extract candidate transactions from an uploaded PDF statement or receipt")
    public ResponseEntity<List<ExtractedTransactionDto>> extractPdf(@RequestParam("file") MultipartFile file) {
        try {
            return ResponseEntity.ok(extractionService.extractFromPdf(file.getBytes()));
        } catch (IOException ex) {
            throw new BusinessRuleException("Failed to read uploaded file");
        }
    }

    @PostMapping("/anomaly-check")
    @Operation(summary = "Run ML anomaly alert check via Python ML Intelligence Service")
    public ResponseEntity<Map<String, Object>> checkAnomaly(@RequestBody Map<String, Object> payload) {
        return ResponseEntity.ok(mlClient.detectAnomaly(payload));
    }

    @PostMapping("/forecast")
    @Operation(summary = "Run ML expense and cash-flow forecast via Python ML Intelligence Service")
    public ResponseEntity<Map<String, Object>> forecast(@RequestBody Map<String, Object> payload) {
        return ResponseEntity.ok(mlClient.forecast(payload));
    }
}
