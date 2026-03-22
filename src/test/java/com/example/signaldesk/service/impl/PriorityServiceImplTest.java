package com.example.signaldesk.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.signaldesk.entity.CaseRecord;
import com.example.signaldesk.enums.CaseCategory;
import com.example.signaldesk.enums.CaseSource;
import com.example.signaldesk.enums.CaseStatus;
import com.example.signaldesk.enums.PriorityLevel;
import com.example.signaldesk.service.model.ClassificationResult;
import com.example.signaldesk.service.model.PriorityAssessment;
import org.junit.jupiter.api.Test;

class PriorityServiceImplTest {

    private final PriorityServiceImpl priorityService = new PriorityServiceImpl();

    @Test
    void assessPriorityShouldReturnCriticalForLeakedDataConcern() {
        CaseRecord caseRecord = caseRecord(
                "Customer reports leaked data and a serious security issue affecting their account."
        );
        ClassificationResult classificationResult = new ClassificationResult(
                "Security incident involving leaked data.",
                CaseCategory.COMPLIANCE,
                90
        );

        PriorityAssessment assessment = priorityService.assessPriority(caseRecord, classificationResult);

        assertEquals(PriorityLevel.CRITICAL, assessment.priority());
        assertTrue(assessment.riskScore() >= 0.90);
        assertTrue(assessment.confidenceScore() >= 80);
    }

    @Test
    void assessPriorityShouldBumpRiskForRepeatedFailures() {
        ClassificationResult classificationResult = new ClassificationResult(
                "Repeated billing failure.",
                CaseCategory.BILLING,
                85
        );

        PriorityAssessment baseline = priorityService.assessPriority(
                caseRecord("Customer says payment failed once and needs help."),
                classificationResult
        );
        PriorityAssessment repeatedFailure = priorityService.assessPriority(
                caseRecord("Customer says payment failed twice again and they need help urgently."),
                classificationResult
        );

        assertTrue(repeatedFailure.riskScore() > baseline.riskScore());
        assertTrue(repeatedFailure.priority().ordinal() >= baseline.priority().ordinal());
    }

    @Test
    void assessPriorityShouldReturnHighForRetentionThreat() {
        CaseRecord caseRecord = caseRecord(
                "Customer is threatening to cancel after repeated issues and wants an answer today."
        );
        ClassificationResult classificationResult = new ClassificationResult(
                "Retention risk due to cancellation threat.",
                CaseCategory.RETENTION,
                82
        );

        PriorityAssessment assessment = priorityService.assessPriority(caseRecord, classificationResult);

        assertTrue(assessment.priority().ordinal() >= PriorityLevel.HIGH.ordinal());
        assertTrue(assessment.riskScore() >= 0.60);
    }

    private CaseRecord caseRecord(String rawText) {
        return CaseRecord.builder()
                .source(CaseSource.EMAIL)
                .rawText(rawText)
                .status(CaseStatus.NEW)
                .build();
    }
}
