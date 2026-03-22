package com.example.signaldesk.service.impl;

import com.example.signaldesk.entity.CaseRecord;
import com.example.signaldesk.enums.CaseCategory;
import com.example.signaldesk.enums.PriorityLevel;
import com.example.signaldesk.exception.BadRequestException;
import com.example.signaldesk.service.PriorityService;
import com.example.signaldesk.service.model.ClassificationResult;
import com.example.signaldesk.service.model.PriorityAssessment;
import org.springframework.stereotype.Service;

@Service
public class PriorityServiceImpl implements PriorityService {

    @Override
    public PriorityAssessment assessPriority(CaseRecord caseRecord, ClassificationResult classificationResult) {
        if (caseRecord == null || classificationResult == null) {
            throw new BadRequestException("Case and classification result are required for priority assessment.");
        }

        String text = caseRecord.getRawText() == null
                ? ""
                : caseRecord.getRawText().toLowerCase().replaceAll("\\s+", " ").trim();

        double riskScore = baseRiskForCategory(classificationResult.category());
        int signalCount = 0;

        if (containsThreateningToCancel(text)) {
            riskScore += 0.35;
            signalCount++;
        }
        if (containsPayrollTomorrow(text)) {
            riskScore += 0.45;
            signalCount++;
        }
        if (containsSecurityIssue(text)) {
            riskScore += 0.45;
            signalCount++;
        }
        if (containsRepeatedFailure(text)) {
            riskScore += 0.15;
            signalCount++;
        }
        if (containsUrgency(text)) {
            riskScore += 0.10;
            signalCount++;
        }

        riskScore = roundToTwoDecimals(Math.max(0.05, Math.min(riskScore, 1.0)));
        PriorityLevel priority = toPriorityLevel(riskScore);
        int confidenceScore = Math.max(55, Math.min(95, 60 + signalCount * 10 + categoryConfidenceBoost(classificationResult.category())));

        return new PriorityAssessment(priority, riskScore, confidenceScore);
    }

    private double baseRiskForCategory(CaseCategory category) {
        return switch (category) {
            case BILLING -> 0.25;
            case ACCOUNT_ACCESS -> 0.30;
            case INCIDENT -> 0.45;
            case RETENTION -> 0.35;
            case COMPLIANCE -> 0.50;
            case GENERAL -> 0.20;
        };
    }

    private int categoryConfidenceBoost(CaseCategory category) {
        return category == CaseCategory.GENERAL ? 0 : 10;
    }

    private PriorityLevel toPriorityLevel(double riskScore) {
        if (riskScore >= 0.85) {
            return PriorityLevel.CRITICAL;
        }
        if (riskScore >= 0.60) {
            return PriorityLevel.HIGH;
        }
        if (riskScore >= 0.30) {
            return PriorityLevel.MEDIUM;
        }
        return PriorityLevel.LOW;
    }

    private boolean containsThreateningToCancel(String text) {
        return text.contains("threatening to cancel")
                || text.contains("will cancel")
                || text.contains("going to cancel")
                || text.contains("canceling")
                || text.contains("cancel if");
    }

    private boolean containsPayrollTomorrow(String text) {
        return text.contains("payroll tomorrow")
                || (text.contains("payroll") && text.contains("tomorrow"));
    }

    private boolean containsSecurityIssue(String text) {
        return text.contains("security issue")
                || text.contains("leaked data")
                || text.contains("data leak")
                || text.contains("exposed")
                || text.contains("breach");
    }

    private boolean containsRepeatedFailure(String text) {
        return text.contains("failed twice")
                || text.contains("payment failed twice")
                || text.contains("repeated")
                || text.contains("multiple times")
                || text.contains("again")
                || text.contains("twice");
    }

    private boolean containsUrgency(String text) {
        return text.contains("urgent")
                || text.contains("asap")
                || text.contains("immediately")
                || text.contains("today");
    }

    private double roundToTwoDecimals(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
