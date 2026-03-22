package com.example.signaldesk.service;

import com.example.signaldesk.entity.CaseRecord;
import com.example.signaldesk.service.model.ClassificationResult;

public interface ClassificationService {

    ClassificationResult classify(CaseRecord caseRecord);
}
