package com.example.signaldesk.service.impl;

import com.example.signaldesk.dto.request.SubmitCaseRequest;
import com.example.signaldesk.entity.CaseRecord;
import com.example.signaldesk.enums.CaseStatus;
import com.example.signaldesk.exception.BadRequestException;
import com.example.signaldesk.repository.CaseRecordRepository;
import com.example.signaldesk.service.IntakeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class IntakeServiceImpl implements IntakeService {

    private final CaseRecordRepository caseRecordRepository;

    @Override
    @Transactional
    public CaseRecord createCase(SubmitCaseRequest request) {
        if (request == null) {
            throw new BadRequestException("Submit case request is required.");
        }

        String rawText = request.getRawText() == null ? null : request.getRawText().trim();
        if (request.getSource() == null || rawText == null || rawText.isBlank()) {
            throw new BadRequestException("Case source and raw text are required.");
        }

        CaseRecord caseRecord = CaseRecord.builder()
                .source(request.getSource())
                .rawText(rawText)
                .status(CaseStatus.NEW)
                .build();

        return caseRecordRepository.save(caseRecord);
    }
}
