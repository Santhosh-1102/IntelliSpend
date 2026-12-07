package com.intellispend.finance.controller;

import java.math.BigDecimal;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.intellispend.common.security.SecurityUtils;
import com.intellispend.finance.dto.SavingsGoalRequest;
import com.intellispend.finance.dto.SavingsGoalResponse;
import com.intellispend.finance.service.GoalService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/goals")
@Tag(name = "Savings Goals", description = "Financial goals and progress tracking")
public class GoalController {

    private final GoalService goalService;

    public GoalController(GoalService goalService) {
        this.goalService = goalService;
    }

    @PostMapping
    @Operation(summary = "Create a savings goal")
    public ResponseEntity<SavingsGoalResponse> create(@Valid @RequestBody SavingsGoalRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(goalService.create(SecurityUtils.currentUserId(), request));
    }

    @GetMapping
    @Operation(summary = "List user savings goals")
    public ResponseEntity<List<SavingsGoalResponse>> list() {
        return ResponseEntity.ok(goalService.list(SecurityUtils.currentUserId()));
    }

    @PostMapping("/{id}/contribute")
    @Operation(summary = "Contribute an amount toward a savings goal")
    public ResponseEntity<SavingsGoalResponse> contribute(
            @PathVariable Long id,
            @RequestParam BigDecimal amount) {
        return ResponseEntity.ok(goalService.contribute(SecurityUtils.currentUserId(), id, amount));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a savings goal")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        goalService.delete(SecurityUtils.currentUserId(), id);
        return ResponseEntity.noContent().build();
    }
}
