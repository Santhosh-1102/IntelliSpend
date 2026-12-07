package com.intellispend.ai.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.intellispend.ai.dto.AutomationDtos.AutomationRuleRequest;
import com.intellispend.ai.dto.AutomationDtos.AutomationRuleResponse;
import com.intellispend.ai.dto.AutomationDtos.NotificationResponse;
import com.intellispend.ai.service.AutomationService;
import com.intellispend.common.security.SecurityUtils;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1")
@Tag(name = "Automations & Notifications", description = "Intelligent financial rules and event notifications")
public class AutomationController {

    private final AutomationService automationService;

    public AutomationController(AutomationService automationService) {
        this.automationService = automationService;
    }

    @PostMapping("/automations")
    @Operation(summary = "Create an automated financial workflow rule")
    public ResponseEntity<AutomationRuleResponse> createRule(@Valid @RequestBody AutomationRuleRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(automationService.createRule(SecurityUtils.currentUserId(), request));
    }

    @GetMapping("/automations")
    @Operation(summary = "List user automation rules")
    public ResponseEntity<List<AutomationRuleResponse>> listRules() {
        return ResponseEntity.ok(automationService.listRules(SecurityUtils.currentUserId()));
    }

    @DeleteMapping("/automations/{id}")
    @Operation(summary = "Delete an automation rule")
    public ResponseEntity<Void> deleteRule(@PathVariable Long id) {
        automationService.deleteRule(SecurityUtils.currentUserId(), id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/notifications")
    @Operation(summary = "List user notifications")
    public ResponseEntity<List<NotificationResponse>> listNotifications() {
        return ResponseEntity.ok(automationService.listNotifications(SecurityUtils.currentUserId()));
    }

    @PatchMapping("/notifications/{id}/read")
    @Operation(summary = "Mark a notification as read")
    public ResponseEntity<NotificationResponse> markRead(@PathVariable Long id) {
        return ResponseEntity.ok(automationService.markRead(SecurityUtils.currentUserId(), id));
    }
}
