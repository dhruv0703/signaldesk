package com.example.signaldesk.dto.response;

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
@Schema(description = "Stored reviewer decision for a case.")
public class ReviewDecisionResponse {

    @Schema(description = "Review decision identifier.")
    private UUID id;
    @Schema(description = "Whether the result was approved.")
    private Boolean approved;
    @Schema(description = "Reviewer-adjusted final priority, if provided.")
    private PriorityLevel finalPriority;
    @Schema(description = "Reviewer-adjusted final owner, if provided.")
    private String finalOwner;
    @Schema(description = "Edited customer reply, if provided.")
    private String editedReply;
    @Schema(description = "Internal reviewer notes, if provided.")
    private String reviewerNotes;
    @Schema(description = "Review timestamp.")
    private Instant reviewedAt;
}
