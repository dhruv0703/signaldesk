package com.example.signaldesk.dto.response;

import com.example.signaldesk.enums.CaseSource;
import com.example.signaldesk.enums.CaseStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Full case view including current analysis, audit logs, and review decision.")
public class CaseDetailsResponse {

    @Schema(description = "Case identifier.")
    private UUID caseId;
    @Schema(description = "Case source channel.")
    private CaseSource source;
    @Schema(description = "Original raw inbound text.")
    private String rawText;
    @Schema(description = "Current case processing status.")
    private CaseStatus status;
    @Schema(description = "Case creation timestamp.")
    private Instant createdAt;
    @Schema(description = "Case update timestamp.")
    private Instant updatedAt;
    @Schema(description = "Current analysis result, if analysis has completed enough to produce one.")
    private AnalysisResultResponse analysisResult;
    @Builder.Default
    @Schema(description = "Audit logs captured for the case.")
    private List<AuditLogResponse> auditLogs = List.of();
    @Schema(description = "Review decision, if one has been submitted.")
    private ReviewDecisionResponse reviewDecision;
}
