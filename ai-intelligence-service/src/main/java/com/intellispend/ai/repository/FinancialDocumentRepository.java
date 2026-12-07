package com.intellispend.ai.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.intellispend.ai.entity.FinancialDocument;

public interface FinancialDocumentRepository extends JpaRepository<FinancialDocument, Long> {

    List<FinancialDocument> findByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<FinancialDocument> findByIdAndUserId(Long id, Long userId);
}
