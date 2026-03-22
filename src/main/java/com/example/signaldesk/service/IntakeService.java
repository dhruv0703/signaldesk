package com.example.signaldesk.service;

import com.example.signaldesk.dto.request.SubmitCaseRequest;
import com.example.signaldesk.entity.CaseRecord;

public interface IntakeService {

    CaseRecord createCase(SubmitCaseRequest request);
}
