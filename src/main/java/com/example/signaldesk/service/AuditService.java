package com.example.signaldesk.service;

import com.example.signaldesk.entity.AnalysisResult;
import com.example.signaldesk.entity.AuditLog;
import com.example.signaldesk.entity.CaseRecord;
import com.example.signaldesk.enums.AnalysisStage;
import com.example.signaldesk.enums.AuditSeverity;
import java.util.List;

public interface AuditService {

    AuditLog recordStageLog(
            CaseRecord caseRecord,
            AnalysisStage stage,
            String message,
            AuditSeverity severity
    );

    List<AuditLog> generateAuditLogs(CaseRecord caseRecord, AnalysisResult analysisResult);
}
