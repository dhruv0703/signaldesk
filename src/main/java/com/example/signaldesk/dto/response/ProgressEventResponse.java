package com.example.signaldesk.dto.response;

import com.example.signaldesk.enums.AnalysisStage;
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
@Schema(description = "Live progress event delivered over Server-Sent Events during analysis.")
public class ProgressEventResponse {

    @Schema(description = "Case identifier.")
    private UUID caseId;
    @Schema(description = "Current analysis stage.")
    private AnalysisStage stage;
    @Schema(description = "Human-readable progress message.")
    private String message;
    @Schema(description = "Event timestamp.")
    private Instant timestamp;
}
