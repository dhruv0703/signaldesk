package com.example.signaldesk.dto.response;

import com.example.signaldesk.enums.AnalysisStage;
import com.example.signaldesk.enums.AuditSeverity;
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
@Schema(description = "Audit log entry produced during analysis.")
public class AuditLogResponse {

    @Schema(description = "Audit log identifier.")
    private UUID id;
    @Schema(description = "Analysis stage that produced the log entry.")
    private AnalysisStage stage;
    @Schema(description = "Audit severity level.")
    private AuditSeverity severity;
    @Schema(description = "Audit message.")
    private String message;
    @Schema(description = "Audit log timestamp.")
    private Instant createdAt;
}
