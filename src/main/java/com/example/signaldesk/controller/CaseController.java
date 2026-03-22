package com.example.signaldesk.controller;

import com.example.signaldesk.dto.request.SubmitCaseRequest;
import com.example.signaldesk.dto.response.CaseDetailsResponse;
import com.example.signaldesk.dto.response.SubmitCaseResponse;
import com.example.signaldesk.entity.CaseRecord;
import com.example.signaldesk.service.AnalysisOrchestratorService;
import com.example.signaldesk.service.CaseService;
import com.example.signaldesk.service.IntakeService;
import com.example.signaldesk.service.ProgressStreamService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api/cases")
@RequiredArgsConstructor
@Tag(name = "Cases", description = "Case intake, retrieval, and live progress streaming endpoints.")
public class CaseController {

    private final IntakeService intakeService;
    private final AnalysisOrchestratorService analysisOrchestratorService;
    private final CaseService caseService;
    private final ProgressStreamService progressStreamService;

    @PostMapping
    @Operation(
            summary = "Submit a new case",
            description = "Creates a case record and triggers asynchronous analysis.",
            responses = {
                    @ApiResponse(responseCode = "202", description = "Case accepted for analysis"),
                    @ApiResponse(responseCode = "400", description = "Invalid request payload")
            }
    )
    public ResponseEntity<SubmitCaseResponse> submitCase(@Valid @RequestBody SubmitCaseRequest request) {
        CaseRecord caseRecord = intakeService.createCase(request);
        analysisOrchestratorService.runAnalysisAsync(caseRecord.getId());

        SubmitCaseResponse response = SubmitCaseResponse.builder()
                .caseId(caseRecord.getId())
                .status(caseRecord.getStatus())
                .createdAt(caseRecord.getCreatedAt())
                .build();

        return ResponseEntity.status(HttpStatus.ACCEPTED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(
            summary = "Get case details",
            description = "Returns case metadata plus any available analysis, audit, and review data.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Case found"),
                    @ApiResponse(responseCode = "404", description = "Case not found")
            }
    )
    public ResponseEntity<CaseDetailsResponse> getCaseDetails(
            @Parameter(description = "Case identifier") @PathVariable UUID id
    ) {
        return ResponseEntity.ok(caseService.getCaseDetails(id));
    }

    @GetMapping(path = "/{id}/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    @Operation(
            summary = "Stream case progress",
            description = "Subscribes to server-sent events for live analysis progress updates.",
            responses = {
                    @ApiResponse(
                            responseCode = "200",
                            description = "SSE stream opened",
                            content = @Content(
                                    mediaType = MediaType.TEXT_EVENT_STREAM_VALUE,
                                    examples = @ExampleObject(value = "event: progress")
                            )
                    )
            }
    )
    public ResponseEntity<SseEmitter> streamCaseProgress(
            @Parameter(description = "Case identifier") @PathVariable UUID id
    ) {
        return ResponseEntity.ok(progressStreamService.subscribe(id));
    }
}
