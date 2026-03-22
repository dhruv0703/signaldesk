package com.example.signaldesk.service.model;

import com.example.signaldesk.entity.AnalysisResult;
import com.example.signaldesk.entity.AuditLog;
import com.example.signaldesk.entity.CaseRecord;
import java.util.ArrayList;
import java.util.List;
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
public class PipelineContext {

    private CaseRecord caseRecord;
    private ClassificationResult classificationResult;
    private PriorityAssessment priorityAssessment;
    private OwnerRecommendation ownerRecommendation;
    private DraftReplyResult draftReplyResult;
    private String suggestedActions;
    private AnalysisResult analysisResult;
    @Builder.Default
    private List<AuditLog> auditLogs = new ArrayList<>();
}
