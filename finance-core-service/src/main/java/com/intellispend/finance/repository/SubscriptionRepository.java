package com.intellispend.finance.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.intellispend.finance.entity.Subscription;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    List<Subscription> findByUserIdOrderByNextRenewalDateAsc(Long userId);

    Optional<Subscription> findByIdAndUserId(Long id, Long userId);

    Optional<Subscription> findByUserIdAndMerchantIgnoreCase(Long userId, String merchant);
}
