package com.example.signaldesk.service.impl;

import com.example.signaldesk.dto.response.CaseDetailsResponse;
import com.example.signaldesk.entity.CaseRecord;
import com.example.signaldesk.exception.BadRequestException;
import com.example.signaldesk.exception.ResourceNotFoundException;
import com.example.signaldesk.mapper.CaseResponseMapper;
import com.example.signaldesk.repository.AnalysisResultRepository;
import com.example.signaldesk.repository.AuditLogRepository;
import com.example.signaldesk.repository.CaseRecordRepository;
import com.example.signaldesk.repository.ReviewDecisionRepository;
import com.example.signaldesk.service.CaseService;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CaseServiceImpl implements CaseService {

    private final CaseRecordRepository caseRecordRepository;
    private final AnalysisResultRepository analysisResultRepository;
    private final AuditLogRepository auditLogRepository;
    private final ReviewDecisionRepository reviewDecisionRepository;
    private final CaseResponseMapper caseResponseMapper;

    @Override
    @Transactional(readOnly = true)
    public CaseDetailsResponse getCaseDetails(UUID caseId) {
        if (caseId == null) {
            throw new BadRequestException("Case id is required.");
        }

        CaseRecord caseRecord = caseRecordRepository.findById(caseId)
                .orElseThrow(() -> new ResourceNotFoundException("Case not found for id: " + caseId));

        return caseResponseMapper.toCaseDetailsResponse(
                caseRecord,
                analysisResultRepository.findByCaseRecordId(caseId).orElse(null),
                auditLogRepository.findAllByCaseRecordIdOrderByCreatedAtAsc(caseId),
                reviewDecisionRepository.findByCaseRecordId(caseId).orElse(null)
        );
    }
}
