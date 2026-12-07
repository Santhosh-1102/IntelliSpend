package com.intellispend.finance.service;

import java.util.List;

import com.intellispend.finance.dto.SubscriptionRequest;
import com.intellispend.finance.dto.SubscriptionResponse;

public interface SubscriptionService {

    SubscriptionResponse create(Long userId, SubscriptionRequest request);

    List<SubscriptionResponse> list(Long userId);

    List<SubscriptionResponse> detectFromTransactions(Long userId);

    void delete(Long userId, Long subscriptionId);
}
