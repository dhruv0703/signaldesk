package com.example.signaldesk.dto.response;

import com.example.signaldesk.enums.CaseCategory;
import com.example.signaldesk.enums.PriorityLevel;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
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
@Schema(description = "Structured analysis result produced by the SignalDesk pipeline.")
public class AnalysisResultResponse {

    @Schema(description = "Analysis result identifier.")
    private UUID id;
    @Schema(description = "Concise summary of the inbound case.")
    private String summary;
    @Schema(description = "Heuristically inferred case category.")
    private CaseCategory category;
    @Schema(description = "Computed case priority.")
    private PriorityLevel priority;
    @Schema(description = "Risk score from 0.0 to 1.0.")
    private Double riskScore;
    @Schema(description = "Suggested owner or team.")
    private String suggestedOwner;
    @Schema(description = "Serialized suggested actions list.")
    private String suggestedActions;
    @Schema(description = "Draft customer-safe reply.")
    private String draftReply;
    @Schema(description = "Overall confidence score from 0 to 100.")
    private Integer confidenceScore;
    @Schema(description = "Analysis creation timestamp.")
    private Instant createdAt;
    @Schema(description = "Last analysis update timestamp.")
    private Instant updatedAt;
}
