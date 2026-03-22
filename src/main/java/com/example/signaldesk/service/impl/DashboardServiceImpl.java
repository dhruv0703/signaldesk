package com.example.signaldesk.service.impl;

import com.example.signaldesk.dto.response.DashboardCaseResponse;
import com.example.signaldesk.entity.AnalysisResult;
import com.example.signaldesk.entity.CaseRecord;
import com.example.signaldesk.entity.ReviewDecision;
import com.example.signaldesk.enums.CaseStatus;
import com.example.signaldesk.mapper.CaseResponseMapper;
import com.example.signaldesk.repository.AnalysisResultRepository;
import com.example.signaldesk.repository.CaseRecordRepository;
import com.example.signaldesk.repository.ReviewDecisionRepository;
import com.example.signaldesk.service.DashboardService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.lang.Nullable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class DashboardServiceImpl implements DashboardService {

    private final CaseRecordRepository caseRecordRepository;
    private final AnalysisResultRepository analysisResultRepository;
    private final ReviewDecisionRepository reviewDecisionRepository;
    private final CaseResponseMapper caseResponseMapper;

    @Override
    @Transactional(readOnly = true)
    public List<DashboardCaseResponse> getQueueCases(@Nullable CaseStatus status) {
        List<CaseRecord> caseRecords = status == null
                ? caseRecordRepository.findAllByOrderByCreatedAtDesc()
                : caseRecordRepository.findAllByStatusOrderByCreatedAtDesc(status);

        return caseRecords.stream()
                .map(this::toDashboardCaseResponse)
                .toList();
    }

    private DashboardCaseResponse toDashboardCaseResponse(CaseRecord caseRecord) {
        AnalysisResult analysisResult = analysisResultRepository.findByCaseRecordId(caseRecord.getId()).orElse(null);
        ReviewDecision reviewDecision = reviewDecisionRepository.findByCaseRecordId(caseRecord.getId()).orElse(null);

        return caseResponseMapper.toDashboardCaseResponse(caseRecord, analysisResult, reviewDecision);
    }
}
