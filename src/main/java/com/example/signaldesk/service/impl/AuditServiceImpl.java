package com.example.signaldesk.service.impl;

import com.example.signaldesk.entity.AnalysisResult;
import com.example.signaldesk.entity.AuditLog;
import com.example.signaldesk.entity.CaseRecord;
import com.example.signaldesk.enums.AnalysisStage;
import com.example.signaldesk.enums.AuditSeverity;
import com.example.signaldesk.enums.CaseCategory;
import com.example.signaldesk.enums.PriorityLevel;
import com.example.signaldesk.exception.BadRequestException;
import com.example.signaldesk.repository.AuditLogRepository;
import com.example.signaldesk.service.AuditService;
import java.util.ArrayList;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuditServiceImpl implements AuditService {

    private final AuditLogRepository auditLogRepository;

    @Override
    @Transactional
    public AuditLog recordStageLog(
            CaseRecord caseRecord,
            AnalysisStage stage,
            String message,
            AuditSeverity severity
    ) {
        if (caseRecord == null || stage == null || severity == null || message == null || message.isBlank()) {
            throw new BadRequestException("Case, stage, severity, and message are required for audit logging.");
        }

        AuditLog auditLog = AuditLog.builder()
                .caseRecord(caseRecord)
                .stage(stage)
                .message(message.trim())
                .severity(severity)
                .build();

        return auditLogRepository.save(auditLog);
    }

    @Override
    @Transactional
    public List<AuditLog> generateAuditLogs(CaseRecord caseRecord, AnalysisResult analysisResult) {
        if (caseRecord == null || analysisResult == null) {
            throw new BadRequestException("Case and analysis result are required for audit generation.");
        }

        List<AuditLog> auditLogs = new ArrayList<>();
        String rawText = caseRecord.getRawText() == null ? "" : caseRecord.getRawText().replaceAll("\\s+", " ").trim();

        if (rawText.length() < 30) {
            auditLogs.add(recordStageLog(
                    caseRecord,
                    AnalysisStage.AUDIT,
                    "Inbound case text is short; analysis may be incomplete.",
                    AuditSeverity.WARNING
            ));
        }

        if (analysisResult.getConfidenceScore() != null && analysisResult.getConfidenceScore() < 60) {
            auditLogs.add(recordStageLog(
                    caseRecord,
                    AnalysisStage.AUDIT,
                    "Analysis confidence is low; reviewer should verify the output.",
                    AuditSeverity.WARNING
            ));
        }

        if (analysisResult.getCategory() == CaseCategory.GENERAL) {
            auditLogs.add(recordStageLog(
                    caseRecord,
                    AnalysisStage.AUDIT,
                    "Case was categorized as GENERAL; manual review is recommended.",
                    AuditSeverity.WARNING
            ));
        }

        if (analysisResult.getPriority() == PriorityLevel.CRITICAL
                && !containsUrgentActionPhrase(analysisResult.getSuggestedActions())) {
            auditLogs.add(recordStageLog(
                    caseRecord,
                    AnalysisStage.AUDIT,
                    "Critical case does not include an explicit urgent action in the suggested actions.",
                    AuditSeverity.WARNING
            ));
        }

        if (auditLogs.isEmpty()) {
            auditLogs.add(recordStageLog(
                    caseRecord,
                    AnalysisStage.AUDIT,
                    "No audit warnings generated.",
                    AuditSeverity.INFO
            ));
        }

        return auditLogs;
    }

    private boolean containsUrgentActionPhrase(String suggestedActions) {
        if (suggestedActions == null || suggestedActions.isBlank()) {
            return false;
        }

        String text = suggestedActions.toLowerCase();
        return text.contains("urgent")
                || text.contains("immediately")
                || text.contains("escalate now")
                || text.contains("engage on-call")
                || text.contains("right away");
    }
}
