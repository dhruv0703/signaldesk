package com.example.signaldesk.service;

import com.example.signaldesk.entity.CaseRecord;
import com.example.signaldesk.service.model.ClassificationResult;
import com.example.signaldesk.service.model.PriorityAssessment;

public interface PriorityService {

    PriorityAssessment assessPriority(CaseRecord caseRecord, ClassificationResult classificationResult);
}
