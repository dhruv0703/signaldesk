package com.example.signaldesk.service.impl;

import com.example.signaldesk.entity.CaseRecord;
import com.example.signaldesk.enums.CaseCategory;
import com.example.signaldesk.enums.PriorityLevel;
import com.example.signaldesk.exception.BadRequestException;
import com.example.signaldesk.service.ai.AiAnalysisProvider;
import com.example.signaldesk.service.DraftReplyService;
import com.example.signaldesk.service.model.ClassificationResult;
import com.example.signaldesk.service.model.DraftReplyResult;
import com.example.signaldesk.service.model.OwnerRecommendation;
import com.example.signaldesk.service.model.PriorityAssessment;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class DraftReplyServiceImpl implements DraftReplyService {

    private final AiAnalysisProvider aiAnalysisProvider;

    @Override
    public DraftReplyResult generateDraftReply(
            CaseRecord caseRecord,
            ClassificationResult classificationResult,
            PriorityAssessment priorityAssessment,
            OwnerRecommendation ownerRecommendation
    ) {
        if (caseRecord == null || classificationResult == null || priorityAssessment == null || ownerRecommendation == null) {
            throw new BadRequestException("All analysis inputs are required to generate a draft reply.");
        }

        String draftReply = aiAnalysisProvider.draftReply(
                classificationResult.category(),
                priorityAssessment.priority()
        );
        int confidenceScore = classificationResult.category() == CaseCategory.GENERAL ? 70 : 84;
        if (priorityAssessment.priority() == PriorityLevel.CRITICAL) {
            confidenceScore = Math.min(92, confidenceScore + 4);
        }

        return new DraftReplyResult(draftReply, confidenceScore);
    }
}
