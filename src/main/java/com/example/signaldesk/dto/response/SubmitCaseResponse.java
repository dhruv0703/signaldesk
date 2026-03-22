package com.example.signaldesk.dto.response;

import com.example.signaldesk.enums.CaseStatus;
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
@Schema(description = "Response returned after a case is accepted for processing.")
public class SubmitCaseResponse {

    @Schema(description = "Created case identifier.")
    private UUID caseId;
    @Schema(description = "Current case status after submission.", example = "NEW")
    private CaseStatus status;
    @Schema(description = "Case creation timestamp.")
    private Instant createdAt;
}
