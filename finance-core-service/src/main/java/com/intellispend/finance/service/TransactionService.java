package com.intellispend.finance.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.intellispend.common.dto.PagedResponse;
import com.intellispend.common.enums.TransactionType;
import com.intellispend.finance.dto.TransactionRequest;
import com.intellispend.finance.dto.TransactionResponse;

public interface TransactionService {

    TransactionResponse create(Long userId, TransactionRequest request);

    TransactionResponse getById(Long userId, Long transactionId);

    PagedResponse<TransactionResponse> search(
            Long userId,
            TransactionType type,
            String category,
            Long accountId,
            String merchant,
            LocalDateTime from,
            LocalDateTime to,
            BigDecimal minAmount,
            BigDecimal maxAmount,
            int page,
            int size);

    TransactionResponse update(Long userId, Long transactionId, TransactionRequest request);

    void delete(Long userId, Long transactionId);
}
