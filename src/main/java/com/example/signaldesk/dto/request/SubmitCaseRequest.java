package com.example.signaldesk.dto.request;

import com.example.signaldesk.enums.CaseSource;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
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
@Schema(description = "Request payload for submitting a new inbound case for analysis.")
public class SubmitCaseRequest {

    @NotNull
    @Schema(description = "Channel where the case originated.", example = "EMAIL")
    private CaseSource source;

    @NotBlank
    @Size(max = 10000)
    @Schema(
            description = "Raw inbound message or support text to analyze.",
            example = "Customer says payment failed twice and they are threatening to cancel."
    )
    private String rawText;
}
