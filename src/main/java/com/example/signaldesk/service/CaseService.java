package com.example.signaldesk.service;

import com.example.signaldesk.dto.response.CaseDetailsResponse;
import java.util.UUID;

public interface CaseService {

    CaseDetailsResponse getCaseDetails(UUID caseId);
}
