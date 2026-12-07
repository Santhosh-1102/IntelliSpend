package com.intellispend.finance.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.intellispend.common.security.SecurityUtils;
import com.intellispend.finance.dto.SubscriptionRequest;
import com.intellispend.finance.dto.SubscriptionResponse;
import com.intellispend.finance.service.SubscriptionService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/subscriptions")
@Tag(name = "Subscriptions", description = "Recurring payment intelligence and price-hike detection")
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    public SubscriptionController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @PostMapping
    @Operation(summary = "Register a recurring subscription")
    public ResponseEntity<SubscriptionResponse> create(@Valid @RequestBody SubscriptionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(subscriptionService.create(SecurityUtils.currentUserId(), request));
    }

    @GetMapping
    @Operation(summary = "List subscriptions")
    public ResponseEntity<List<SubscriptionResponse>> list() {
        return ResponseEntity.ok(subscriptionService.list(SecurityUtils.currentUserId()));
    }

    @PostMapping("/detect")
    @Operation(summary = "Detect recurring subscriptions and price increases from transaction history")
    public ResponseEntity<List<SubscriptionResponse>> detect() {
        return ResponseEntity.ok(subscriptionService.detectFromTransactions(SecurityUtils.currentUserId()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a subscription")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        subscriptionService.delete(SecurityUtils.currentUserId(), id);
        return ResponseEntity.noContent().build();
    }
}
