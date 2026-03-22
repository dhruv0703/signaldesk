package com.example.signaldesk.dto.response;

import com.example.signaldesk.enums.CaseCategory;
import com.example.signaldesk.enums.CaseSource;
import com.example.signaldesk.enums.CaseStatus;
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
@Schema(description = "Lightweight queue view for dashboard case listings.")
public class DashboardCaseResponse {

    @Schema(description = "Case identifier.")
    private UUID caseId;
    @Schema(description = "Case source channel.")
    private CaseSource source;
    @Schema(description = "Current case status.")
    private CaseStatus status;
    @Schema(description = "Short preview of the raw inbound text.")
    private String rawTextPreview;
    @Schema(description = "Current analysis summary, if available.")
    private String summary;
    @Schema(description = "Current analysis category, if available.")
    private CaseCategory category;
    @Schema(description = "Current analysis priority, if available.")
    private PriorityLevel priority;
    @Schema(description = "Current risk score, if available.")
    private Double riskScore;
    @Schema(description = "Suggested owner, if available.")
    private String suggestedOwner;
    @Schema(description = "Review approval flag, if available.")
    private Boolean approved;
    @Schema(description = "Case creation timestamp.")
    private Instant createdAt;
    @Schema(description = "Case update timestamp.")
    private Instant updatedAt;
}
