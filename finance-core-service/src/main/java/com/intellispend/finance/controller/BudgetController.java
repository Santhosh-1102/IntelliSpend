package com.intellispend.finance.controller;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.intellispend.common.security.SecurityUtils;
import com.intellispend.finance.dto.BudgetRecommendationRequest;
import com.intellispend.finance.dto.BudgetRecommendationRequest.BudgetRecommendationResponse;
import com.intellispend.finance.dto.BudgetRequest;
import com.intellispend.finance.dto.BudgetStatusResponse;
import com.intellispend.finance.service.BudgetService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/budgets")
@Tag(name = "Budgets", description = "Monthly category budgets, utilization tracking, and smart recommendations")
public class BudgetController {

    private final BudgetService budgetService;

    public BudgetController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    @PostMapping
    @Operation(summary = "Create a category budget for a month")
    public ResponseEntity<BudgetStatusResponse> create(@Valid @RequestBody BudgetRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(budgetService.create(SecurityUtils.currentUserId(), request));
    }

    @GetMapping
    @Operation(summary = "List budgets with real-time spending utilization")
    public ResponseEntity<List<BudgetStatusResponse>> list(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate month) {
        return ResponseEntity.ok(budgetService.list(SecurityUtils.currentUserId(), month));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get budget status by ID")
    public ResponseEntity<BudgetStatusResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(budgetService.getById(SecurityUtils.currentUserId(), id));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a budget")
    public ResponseEntity<BudgetStatusResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody BudgetRequest request) {
        return ResponseEntity.ok(budgetService.update(SecurityUtils.currentUserId(), id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a budget")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        budgetService.delete(SecurityUtils.currentUserId(), id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/recommendations")
    @Operation(summary = "Generate suggested budget allocations from income and historical spending")
    public ResponseEntity<BudgetRecommendationResponse> recommend(
            @Valid @RequestBody BudgetRecommendationRequest request) {
        return ResponseEntity.ok(budgetService.recommendAllocations(SecurityUtils.currentUserId(), request));
    }
}
