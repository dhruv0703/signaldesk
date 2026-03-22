package com.example.signaldesk.mapper;

import com.example.signaldesk.dto.response.AnalysisResultResponse;
import com.example.signaldesk.dto.response.AuditLogResponse;
import com.example.signaldesk.dto.response.CaseDetailsResponse;
import com.example.signaldesk.dto.response.DashboardCaseResponse;
import com.example.signaldesk.dto.response.ReviewDecisionResponse;
import com.example.signaldesk.entity.AnalysisResult;
import com.example.signaldesk.entity.AuditLog;
import com.example.signaldesk.entity.CaseRecord;
import com.example.signaldesk.entity.ReviewDecision;
import java.util.List;
import org.springframework.stereotype.Component;

@Component
public class CaseResponseMapper {

    public CaseDetailsResponse toCaseDetailsResponse(
            CaseRecord caseRecord,
            AnalysisResult analysisResult,
            List<AuditLog> auditLogs,
            ReviewDecision reviewDecision
    ) {
        return CaseDetailsResponse.builder()
                .caseId(caseRecord.getId())
                .source(caseRecord.getSource())
                .rawText(caseRecord.getRawText())
                .status(caseRecord.getStatus())
                .createdAt(caseRecord.getCreatedAt())
                .updatedAt(caseRecord.getUpdatedAt())
                .analysisResult(toAnalysisResultResponse(analysisResult))
                .auditLogs(auditLogs.stream().map(this::toAuditLogResponse).toList())
                .reviewDecision(toReviewDecisionResponse(reviewDecision))
                .build();
    }

    public DashboardCaseResponse toDashboardCaseResponse(
            CaseRecord caseRecord,
            AnalysisResult analysisResult,
            ReviewDecision reviewDecision
    ) {
        return DashboardCaseResponse.builder()
                .caseId(caseRecord.getId())
                .source(caseRecord.getSource())
                .status(caseRecord.getStatus())
                .rawTextPreview(toPreview(caseRecord.getRawText()))
                .summary(analysisResult == null ? null : analysisResult.getSummary())
                .category(analysisResult == null ? null : analysisResult.getCategory())
                .priority(analysisResult == null ? null : analysisResult.getPriority())
                .riskScore(analysisResult == null ? null : analysisResult.getRiskScore())
                .suggestedOwner(analysisResult == null ? null : analysisResult.getSuggestedOwner())
                .approved(reviewDecision == null ? null : reviewDecision.getApproved())
                .createdAt(caseRecord.getCreatedAt())
                .updatedAt(caseRecord.getUpdatedAt())
                .build();
    }

    public ReviewDecisionResponse toReviewDecisionResponse(ReviewDecision reviewDecision) {
        if (reviewDecision == null) {
            return null;
        }

        return ReviewDecisionResponse.builder()
                .id(reviewDecision.getId())
                .approved(reviewDecision.getApproved())
                .finalPriority(reviewDecision.getFinalPriority())
                .finalOwner(reviewDecision.getFinalOwner())
                .editedReply(reviewDecision.getEditedReply())
                .reviewerNotes(reviewDecision.getReviewerNotes())
                .reviewedAt(reviewDecision.getReviewedAt())
                .build();
    }

    private AnalysisResultResponse toAnalysisResultResponse(AnalysisResult analysisResult) {
        if (analysisResult == null) {
            return null;
        }

        return AnalysisResultResponse.builder()
                .id(analysisResult.getId())
                .summary(analysisResult.getSummary())
                .category(analysisResult.getCategory())
                .priority(analysisResult.getPriority())
                .riskScore(analysisResult.getRiskScore())
                .suggestedOwner(analysisResult.getSuggestedOwner())
                .suggestedActions(analysisResult.getSuggestedActions())
                .draftReply(analysisResult.getDraftReply())
                .confidenceScore(analysisResult.getConfidenceScore())
                .createdAt(analysisResult.getCreatedAt())
                .updatedAt(analysisResult.getUpdatedAt())
                .build();
    }

    private AuditLogResponse toAuditLogResponse(AuditLog auditLog) {
        return AuditLogResponse.builder()
                .id(auditLog.getId())
                .stage(auditLog.getStage())
                .severity(auditLog.getSeverity())
                .message(auditLog.getMessage())
                .createdAt(auditLog.getCreatedAt())
                .build();
    }

    private String toPreview(String rawText) {
        if (rawText == null) {
            return null;
        }

        String normalized = rawText.replaceAll("\\s+", " ").trim();
        if (normalized.length() <= 120) {
            return normalized;
        }
        return normalized.substring(0, 117).trim() + "...";
    }
}
