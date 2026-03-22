package com.example.signaldesk.controller;

import com.example.signaldesk.dto.response.DashboardCaseResponse;
import com.example.signaldesk.enums.CaseStatus;
import com.example.signaldesk.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dashboard")
@RequiredArgsConstructor
@Tag(name = "Dashboard", description = "Queue and dashboard listing endpoints.")
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/cases")
    @Operation(
            summary = "List dashboard cases",
            description = "Returns the dashboard queue ordered from newest to oldest with an optional status filter.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Dashboard cases returned")
            }
    )
    public ResponseEntity<List<DashboardCaseResponse>> getQueueCases(
            @Parameter(description = "Optional case status filter") @RequestParam(required = false) CaseStatus status
    ) {
        return ResponseEntity.ok(dashboardService.getQueueCases(status));
    }
}
