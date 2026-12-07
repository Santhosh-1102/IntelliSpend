package com.intellispend.ai.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.intellispend.ai.entity.NotificationRecord;

public interface NotificationRecordRepository extends JpaRepository<NotificationRecord, Long> {

    List<NotificationRecord> findByUserIdOrderByCreatedAtDesc(Long userId);

    Optional<NotificationRecord> findByIdAndUserId(Long id, Long userId);
}
