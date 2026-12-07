package com.intellispend.finance.service;

import com.intellispend.finance.dto.AnalyticsOverviewResponse;

public interface AnalyticsService {

    AnalyticsOverviewResponse getOverview(Long userId, int year, int month);
}
