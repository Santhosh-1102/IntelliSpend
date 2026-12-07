package com.intellispend.ai.service;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import com.intellispend.common.exception.ExternalServiceException;

@Component
public class MlIntelligenceClient {

    private static final Logger log = LoggerFactory.getLogger(MlIntelligenceClient.class);

    private final RestClient restClient;

    public MlIntelligenceClient(
            RestClient.Builder builder,
            @Value("${app.ml-service.base-url:http://localhost:8000}") String mlBaseUrl) {
        this.restClient = builder.baseUrl(mlBaseUrl).build();
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> detectAnomaly(Map<String, Object> payload) {
        try {
            return restClient.post()
                    .uri("/api/v1/ml/anomalies/detect")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .body(Map.class);
        } catch (Exception ex) {
            log.warn("ML anomaly service unavailable: {}", ex.getMessage());
            throw new ExternalServiceException("ML anomaly detection service is currently unavailable");
        }
    }

    @SuppressWarnings("unchecked")
    public Map<String, Object> forecast(Map<String, Object> payload) {
        try {
            return restClient.post()
                    .uri("/api/v1/ml/forecast")
                    .contentType(MediaType.APPLICATION_JSON)
                    .body(payload)
                    .retrieve()
                    .body(Map.class);
        } catch (Exception ex) {
            log.warn("ML forecast service unavailable: {}", ex.getMessage());
            throw new ExternalServiceException("ML forecasting service is currently unavailable");
        }
    }
}
