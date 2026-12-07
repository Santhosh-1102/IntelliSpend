package com.intellispend.ai.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.intellispend.ai.entity.DocumentChunk;

public interface DocumentChunkRepository extends JpaRepository<DocumentChunk, Long> {

    List<DocumentChunk> findByUserIdOrderByIdAsc(Long userId);
}
