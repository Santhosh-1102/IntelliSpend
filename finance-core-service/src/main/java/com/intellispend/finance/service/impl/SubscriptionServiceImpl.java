package com.intellispend.finance.service.impl;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.intellispend.common.enums.TransactionType;
import com.intellispend.common.exception.ResourceNotFoundException;
import com.intellispend.finance.dto.SubscriptionRequest;
import com.intellispend.finance.dto.SubscriptionResponse;
import com.intellispend.finance.entity.Subscription;
import com.intellispend.finance.entity.TransactionRecord;
import com.intellispend.finance.repository.SubscriptionRepository;
import com.intellispend.finance.repository.TransactionRepository;
import com.intellispend.finance.service.SubscriptionService;

@Service
public class SubscriptionServiceImpl implements SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final TransactionRepository transactionRepository;

    public SubscriptionServiceImpl(
            SubscriptionRepository subscriptionRepository,
            TransactionRepository transactionRepository) {
        this.subscriptionRepository = subscriptionRepository;
        this.transactionRepository = transactionRepository;
    }

    @Override
    @Transactional
    public SubscriptionResponse create(Long userId, SubscriptionRequest request) {
        Subscription sub = new Subscription();
        sub.setUserId(userId);
        sub.setMerchant(request.merchant().trim());
        sub.setCategory(request.category().trim().toUpperCase());
        sub.setAmount(request.amount());
        sub.setBillingCycleDays(request.billingCycleDays() != null ? request.billingCycleDays() : 30);
        sub.setNextRenewalDate(request.nextRenewalDate());
        sub.setActive(true);
        return toResponse(subscriptionRepository.save(sub));
    }

    @Override
    @Transactional(readOnly = true)
    public List<SubscriptionResponse> list(Long userId) {
        return subscriptionRepository.findByUserIdOrderByNextRenewalDateAsc(userId)
                .stream()
                .map(SubscriptionServiceImpl::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public List<SubscriptionResponse> detectFromTransactions(Long userId) {
        List<TransactionRecord> expenses = transactionRepository.findByUserIdOrderByOccurredAtDesc(userId).stream()
                .filter(tx -> tx.getType() == TransactionType.EXPENSE && tx.getMerchant() != null && !tx.getMerchant().isBlank())
                .toList();

        Map<String, List<TransactionRecord>> byMerchant = expenses.stream()
                .collect(Collectors.groupingBy(tx -> tx.getMerchant().trim().toLowerCase()));

        List<SubscriptionResponse> detected = new ArrayList<>();
        for (List<TransactionRecord> records : byMerchant.values()) {
            if (records.size() < 2) {
                continue;
            }
            List<TransactionRecord> sorted = records.stream()
                    .sorted(Comparator.comparing(TransactionRecord::getOccurredAt))
                    .toList();
            TransactionRecord prev = sorted.get(sorted.size() - 2);
            TransactionRecord latest = sorted.get(sorted.size() - 1);

            long daysBetween = Math.max(7, ChronoUnit.DAYS.between(
                    prev.getOccurredAt().toLocalDate(), latest.getOccurredAt().toLocalDate()));
            boolean monthlyLike = (daysBetween >= 25 && daysBetween <= 35) || latest.isRecurring();
            if (!monthlyLike) {
                continue;
            }

            Subscription sub = subscriptionRepository
                    .findByUserIdAndMerchantIgnoreCase(userId, latest.getMerchant().trim())
                    .orElseGet(Subscription::new);

            sub.setUserId(userId);
            sub.setMerchant(latest.getMerchant().trim());
            sub.setCategory(latest.getCategory());
            sub.setPreviousAmount(prev.getAmount());
            sub.setAmount(latest.getAmount());
            sub.setBillingCycleDays((int) daysBetween);
            sub.setNextRenewalDate(latest.getOccurredAt().toLocalDate().plusDays(daysBetween));
            sub.setPriceIncreaseDetected(latest.getAmount().compareTo(prev.getAmount()) > 0);
            sub.setActive(true);
            detected.add(toResponse(subscriptionRepository.save(sub)));
        }
        return detected;
    }

    @Override
    @Transactional
    public void delete(Long userId, Long subscriptionId) {
        Subscription sub = subscriptionRepository.findByIdAndUserId(subscriptionId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Subscription not found with id: " + subscriptionId));
        subscriptionRepository.delete(sub);
    }

    private static SubscriptionResponse toResponse(Subscription s) {
        return new SubscriptionResponse(
                s.getId(),
                s.getUserId(),
                s.getMerchant(),
                s.getCategory(),
                s.getAmount(),
                s.getPreviousAmount(),
                s.getBillingCycleDays(),
                s.getNextRenewalDate(),
                s.isPriceIncreaseDetected(),
                s.isActive()
        );
    }
}
