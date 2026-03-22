package com.example.signaldesk.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.signaldesk.dto.response.AnalysisResultResponse;
import com.example.signaldesk.dto.response.AuditLogResponse;
import com.example.signaldesk.dto.response.CaseDetailsResponse;
import com.example.signaldesk.entity.CaseRecord;
import com.example.signaldesk.enums.AnalysisStage;
import com.example.signaldesk.enums.AuditSeverity;
import com.example.signaldesk.enums.CaseCategory;
import com.example.signaldesk.enums.CaseSource;
import com.example.signaldesk.enums.CaseStatus;
import com.example.signaldesk.enums.PriorityLevel;
import com.example.signaldesk.exception.GlobalExceptionHandler;
import com.example.signaldesk.service.AnalysisOrchestratorService;
import com.example.signaldesk.service.CaseService;
import com.example.signaldesk.service.IntakeService;
import com.example.signaldesk.service.ProgressStreamService;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(CaseController.class)
@Import(GlobalExceptionHandler.class)
class CaseControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private IntakeService intakeService;

    @MockitoBean
    private AnalysisOrchestratorService analysisOrchestratorService;

    @MockitoBean
    private CaseService caseService;

    @MockitoBean
    private ProgressStreamService progressStreamService;

    @Test
    void submitCaseShouldReturnAcceptedAndTriggerAsyncAnalysis() throws Exception {
        UUID caseId = UUID.randomUUID();
        Instant createdAt = Instant.parse("2026-03-22T18:00:00Z");
        CaseRecord caseRecord = CaseRecord.builder()
                .id(caseId)
                .source(CaseSource.EMAIL)
                .rawText("Customer says payment failed twice and is threatening to cancel.")
                .status(CaseStatus.NEW)
                .createdAt(createdAt)
                .updatedAt(createdAt)
                .build();

        when(intakeService.createCase(any())).thenReturn(caseRecord);
        when(analysisOrchestratorService.runAnalysisAsync(caseId)).thenReturn(CompletableFuture.completedFuture(null));

        mockMvc.perform(post("/api/cases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "source": "EMAIL",
                                  "rawText": "Customer says payment failed twice and is threatening to cancel."
                                }
                                """))
                .andExpect(status().isAccepted())
                .andExpect(jsonPath("$.caseId").value(caseId.toString()))
                .andExpect(jsonPath("$.status").value("NEW"))
                .andExpect(jsonPath("$.createdAt").value(createdAt.toString()));

        verify(analysisOrchestratorService).runAnalysisAsync(caseId);
    }

    @Test
    void getCaseDetailsShouldReturnNestedCaseData() throws Exception {
        UUID caseId = UUID.randomUUID();
        Instant createdAt = Instant.parse("2026-03-22T18:10:00Z");
        Instant updatedAt = Instant.parse("2026-03-22T18:12:00Z");

        CaseDetailsResponse response = CaseDetailsResponse.builder()
                .caseId(caseId)
                .source(CaseSource.PORTAL)
                .rawText("Customer cannot sign in after password reset and needs account access.")
                .status(CaseStatus.ANALYZED)
                .createdAt(createdAt)
                .updatedAt(updatedAt)
                .analysisResult(AnalysisResultResponse.builder()
                        .id(UUID.randomUUID())
                        .summary("Account access issue after password reset.")
                        .category(CaseCategory.ACCOUNT_ACCESS)
                        .priority(PriorityLevel.MEDIUM)
                        .riskScore(0.40)
                        .suggestedOwner("Platform Support")
                        .suggestedActions("- Validate account access signals.")
                        .draftReply("Thank you for reporting the access issue.")
                        .confidenceScore(82)
                        .createdAt(createdAt)
                        .updatedAt(updatedAt)
                        .build())
                .auditLogs(List.of(
                        AuditLogResponse.builder()
                                .id(UUID.randomUUID())
                                .stage(AnalysisStage.CLASSIFICATION)
                                .severity(AuditSeverity.INFO)
                                .message("Category inferred as ACCOUNT_ACCESS.")
                                .createdAt(createdAt)
                                .build()
                ))
                .build();

        when(caseService.getCaseDetails(caseId)).thenReturn(response);

        mockMvc.perform(get("/api/cases/{id}", caseId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.caseId").value(caseId.toString()))
                .andExpect(jsonPath("$.status").value("ANALYZED"))
                .andExpect(jsonPath("$.analysisResult.category").value("ACCOUNT_ACCESS"))
                .andExpect(jsonPath("$.analysisResult.suggestedOwner").value("Platform Support"))
                .andExpect(jsonPath("$.auditLogs[0].stage").value("CLASSIFICATION"))
                .andExpect(jsonPath("$.reviewDecision").doesNotExist());
    }

    @Test
    void submitCaseShouldRejectInvalidPayload() throws Exception {
        mockMvc.perform(post("/api/cases")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "source": "EMAIL",
                                  "rawText": ""
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.path").value("/api/cases"));
    }
}
