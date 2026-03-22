package com.example.signaldesk.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.example.signaldesk.entity.CaseRecord;
import com.example.signaldesk.enums.CaseCategory;
import com.example.signaldesk.enums.CaseSource;
import com.example.signaldesk.enums.CaseStatus;
import com.example.signaldesk.service.ai.HeuristicAiAnalysisProvider;
import com.example.signaldesk.service.model.ClassificationResult;
import org.junit.jupiter.api.Test;

class ClassificationServiceImplTest {

    private final ClassificationServiceImpl classificationService =
            new ClassificationServiceImpl(new HeuristicAiAnalysisProvider());

    @Test
    void classifyShouldReturnBillingForPaymentCase() {
        CaseRecord caseRecord = caseRecord(
                "Customer says payment failed twice on the invoice and is asking for a refund today."
        );

        ClassificationResult result = classificationService.classify(caseRecord);

        assertEquals(CaseCategory.BILLING, result.category());
        assertTrue(result.summary().contains("payment failed twice"));
        assertTrue(result.confidenceScore() >= 70);
    }

    @Test
    void classifyShouldReturnAccountAccessForLoginIssue() {
        CaseRecord caseRecord = caseRecord(
                "User cannot sign in after password reset and still has no access to the account."
        );

        ClassificationResult result = classificationService.classify(caseRecord);

        assertEquals(CaseCategory.ACCOUNT_ACCESS, result.category());
        assertTrue(result.confidenceScore() >= 70);
    }

    @Test
    void classifyShouldReturnGeneralWhenNoSignalsMatch() {
        CaseRecord caseRecord = caseRecord(
                "Customer wants clarification on next quarter onboarding documentation."
        );

        ClassificationResult result = classificationService.classify(caseRecord);

        assertEquals(CaseCategory.GENERAL, result.category());
        assertEquals(45, result.confidenceScore());
    }

    private CaseRecord caseRecord(String rawText) {
        return CaseRecord.builder()
                .source(CaseSource.EMAIL)
                .rawText(rawText)
                .status(CaseStatus.NEW)
                .build();
    }
}
