package com.intellispend.finance.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.intellispend.common.enums.TransactionType;
import com.intellispend.finance.entity.TransactionRecord;

public interface TransactionRepository extends
        JpaRepository<TransactionRecord, Long>,
        JpaSpecificationExecutor<TransactionRecord> {

    Optional<TransactionRecord> findByIdAndUserId(Long id, Long userId);

    List<TransactionRecord> findByUserIdOrderByOccurredAtDesc(Long userId);

    List<TransactionRecord> findByUserIdAndOccurredAtBetweenOrderByOccurredAtAsc(
            Long userId, LocalDateTime start, LocalDateTime end);

    @Query("""
            SELECT COALESCE(SUM(t.amount), 0)
            FROM TransactionRecord t
            WHERE t.userId = :userId
              AND t.type = :type
              AND t.occurredAt >= :start
              AND t.occurredAt < :end
            """)
    BigDecimal sumByUserAndTypeAndPeriod(
            @Param("userId") Long userId,
            @Param("type") TransactionType type,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);

    @Query("""
            SELECT COALESCE(SUM(t.amount), 0)
            FROM TransactionRecord t
            WHERE t.userId = :userId
              AND t.type = com.intellispend.common.enums.TransactionType.EXPENSE
              AND UPPER(t.category) = UPPER(:category)
              AND t.occurredAt >= :start
              AND t.occurredAt < :end
            """)
    BigDecimal sumExpenseByUserAndCategoryAndPeriod(
            @Param("userId") Long userId,
            @Param("category") String category,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);

    @Query("""
            SELECT t.category, COALESCE(SUM(t.amount), 0)
            FROM TransactionRecord t
            WHERE t.userId = :userId
              AND t.type = com.intellispend.common.enums.TransactionType.EXPENSE
              AND t.occurredAt >= :start
              AND t.occurredAt < :end
            GROUP BY t.category
            ORDER BY SUM(t.amount) DESC
            """)
    List<Object[]> sumExpenseGroupedByCategory(
            @Param("userId") Long userId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);

    @Query("""
            SELECT COALESCE(t.merchant, 'UNSPECIFIED'), COALESCE(SUM(t.amount), 0), COUNT(t)
            FROM TransactionRecord t
            WHERE t.userId = :userId
              AND t.type = com.intellispend.common.enums.TransactionType.EXPENSE
              AND t.occurredAt >= :start
              AND t.occurredAt < :end
            GROUP BY COALESCE(t.merchant, 'UNSPECIFIED')
            ORDER BY SUM(t.amount) DESC
            """)
    List<Object[]> sumExpenseGroupedByMerchant(
            @Param("userId") Long userId,
            @Param("start") LocalDateTime start,
            @Param("end") LocalDateTime end);
}
