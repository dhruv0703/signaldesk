package com.example.signaldesk.service;

import com.example.signaldesk.dto.response.DashboardCaseResponse;
import com.example.signaldesk.enums.CaseStatus;
import java.util.List;
import org.springframework.lang.Nullable;

public interface DashboardService {

    List<DashboardCaseResponse> getQueueCases(@Nullable CaseStatus status);
}
