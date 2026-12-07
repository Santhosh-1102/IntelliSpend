package com.intellispend.ai.service;

import java.util.List;

import com.intellispend.ai.dto.ExtractedTransactionDto;

public interface TransactionExtractionService {

    ExtractedTransactionDto extractFromText(String text);

    List<ExtractedTransactionDto> extractFromCsv(String csvContent);

    List<ExtractedTransactionDto> extractFromPdf(byte[] pdfBytes);
}
