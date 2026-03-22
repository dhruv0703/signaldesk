package com.example.signaldesk.service;

import com.example.signaldesk.entity.CaseRecord;
import com.example.signaldesk.service.model.ClassificationResult;
import com.example.signaldesk.service.model.DraftReplyResult;
import com.example.signaldesk.service.model.OwnerRecommendation;
import com.example.signaldesk.service.model.PriorityAssessment;

public interface DraftReplyService {

    DraftReplyResult generateDraftReply(
            CaseRecord caseRecord,
            ClassificationResult classificationResult,
            PriorityAssessment priorityAssessment,
            OwnerRecommendation ownerRecommendation
    );
}
