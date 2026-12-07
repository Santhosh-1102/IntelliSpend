package com.intellispend.finance.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.intellispend.common.security.SecurityUtils;
import com.intellispend.finance.dto.WhatIfSimulationRequest;
import com.intellispend.finance.dto.WhatIfSimulationRequest.WhatIfSimulationResponse;
import com.intellispend.finance.service.SimulatorService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/simulator")
@Tag(name = "What-If Simulator", description = "Scenario simulation using real transaction and account baselines")
public class SimulatorController {

    private final SimulatorService simulatorService;

    public SimulatorController(SimulatorService simulatorService) {
        this.simulatorService = simulatorService;
    }

    @PostMapping("/what-if")
    @Operation(summary = "Simulate future cash flow and affordability under what-if assumptions")
    public ResponseEntity<WhatIfSimulationResponse> simulate(@Valid @RequestBody WhatIfSimulationRequest request) {
        return ResponseEntity.ok(simulatorService.simulate(SecurityUtils.currentUserId(), request));
    }
}
