package com.example.signaldesk.service.impl;

import com.example.signaldesk.entity.CaseRecord;
import com.example.signaldesk.enums.CaseCategory;
import com.example.signaldesk.enums.PriorityLevel;
import com.example.signaldesk.exception.BadRequestException;
import com.example.signaldesk.service.OwnerRecommendationService;
import com.example.signaldesk.service.model.ClassificationResult;
import com.example.signaldesk.service.model.OwnerRecommendation;
import com.example.signaldesk.service.model.PriorityAssessment;
import org.springframework.stereotype.Service;

@Service
public class OwnerRecommendationServiceImpl implements OwnerRecommendationService {

    @Override
    public OwnerRecommendation recommendOwner(
            CaseRecord caseRecord,
            ClassificationResult classificationResult,
            PriorityAssessment priorityAssessment
    ) {
        if (caseRecord == null || classificationResult == null || priorityAssessment == null) {
            throw new BadRequestException("Case, classification result, and priority assessment are required.");
        }

        String owner = switch (classificationResult.category()) {
            case BILLING -> "Billing Ops";
            case ACCOUNT_ACCESS -> "Platform Support";
            case INCIDENT -> "Engineering On-Call";
            case RETENTION -> "Support Lead";
            case COMPLIANCE -> "Security/Legal";
            case GENERAL -> "Operations Desk";
        };

        int confidenceScore = classificationResult.category() == CaseCategory.GENERAL ? 60 : 85;
        if (priorityAssessment.priority() == PriorityLevel.CRITICAL) {
            confidenceScore = Math.min(95, confidenceScore + 5);
        }

        return new OwnerRecommendation(owner, confidenceScore);
    }
}
