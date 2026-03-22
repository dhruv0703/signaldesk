package com.example.signaldesk.controller;

import com.example.signaldesk.dto.request.ReviewDecisionRequest;
import com.example.signaldesk.dto.response.ReviewDecisionResponse;
import com.example.signaldesk.service.ReviewService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/cases")
@RequiredArgsConstructor
@Tag(name = "Review", description = "Reviewer approval and edit endpoints.")
public class ReviewController {

    private final ReviewService reviewService;

    @PostMapping("/{id}/review")
    @Operation(
            summary = "Submit a review decision",
            description = "Approves or edits an analyzed case result and stores the reviewer decision.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Review decision saved"),
                    @ApiResponse(responseCode = "400", description = "Invalid review request"),
                    @ApiResponse(responseCode = "404", description = "Case not found")
            }
    )
    public ResponseEntity<ReviewDecisionResponse> submitReviewDecision(
            @Parameter(description = "Case identifier") @PathVariable UUID id,
            @Valid @RequestBody ReviewDecisionRequest request
    ) {
        return ResponseEntity.ok(reviewService.submitReviewDecision(id, request));
    }
}
