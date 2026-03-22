package com.example.signaldesk.dto.request;

import com.example.signaldesk.enums.PriorityLevel;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
@Schema(description = "Reviewer input for approving or editing an analyzed case.")
public class ReviewDecisionRequest {

    @NotNull
    @Schema(description = "Whether the analyzed result is approved.", example = "true")
    private Boolean approved;

    @Schema(description = "Optional reviewer-adjusted final priority.", example = "HIGH")
    private PriorityLevel finalPriority;

    @Size(max = 100)
    @Schema(description = "Optional reviewer-adjusted final owner or team.", example = "Billing Ops")
    private String finalOwner;

    @Size(max = 10000)
    @Schema(description = "Optional edited customer reply.", example = "We have escalated your billing issue for urgent review.")
    private String editedReply;

    @Size(max = 5000)
    @Schema(description = "Optional internal reviewer notes.", example = "Approved with revised reply wording.")
    private String reviewerNotes;
}
