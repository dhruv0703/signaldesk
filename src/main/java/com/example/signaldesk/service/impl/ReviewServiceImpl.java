package com.example.signaldesk.service.impl;

import com.example.signaldesk.dto.request.ReviewDecisionRequest;
import com.example.signaldesk.dto.response.ReviewDecisionResponse;
import com.example.signaldesk.entity.CaseRecord;
import com.example.signaldesk.entity.ReviewDecision;
import com.example.signaldesk.enums.CaseStatus;
import com.example.signaldesk.exception.BadRequestException;
import com.example.signaldesk.exception.ResourceNotFoundException;
import com.example.signaldesk.mapper.CaseResponseMapper;
import com.example.signaldesk.repository.CaseRecordRepository;
import com.example.signaldesk.repository.ReviewDecisionRepository;
import com.example.signaldesk.service.ReviewService;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReviewServiceImpl implements ReviewService {

    private final CaseRecordRepository caseRecordRepository;
    private final ReviewDecisionRepository reviewDecisionRepository;
    private final CaseResponseMapper caseResponseMapper;

    @Override
    @Transactional
    public ReviewDecisionResponse submitReviewDecision(UUID caseId, ReviewDecisionRequest request) {
        if (caseId == null) {
            throw new BadRequestException("Case id is required.");
        }
        if (request == null) {
            throw new BadRequestException("Review decision request is required.");
        }

        CaseRecord caseRecord = caseRecordRepository.findById(caseId)
                .orElseThrow(() -> new ResourceNotFoundException("Case not found for id: " + caseId));

        ReviewDecision reviewDecision = reviewDecisionRepository.findByCaseRecordId(caseId)
                .orElseGet(() -> ReviewDecision.builder()
                        .caseRecord(caseRecord)
                        .build());

        reviewDecision.setApproved(request.getApproved());
        reviewDecision.setFinalPriority(request.getFinalPriority());
        reviewDecision.setFinalOwner(trimToNull(request.getFinalOwner()));
        reviewDecision.setEditedReply(trimToNull(request.getEditedReply()));
        reviewDecision.setReviewerNotes(trimToNull(request.getReviewerNotes()));

        ReviewDecision savedDecision = reviewDecisionRepository.save(reviewDecision);

        if (Boolean.TRUE.equals(request.getApproved())) {
            caseRecord.setStatus(CaseStatus.REVIEWED);
            caseRecordRepository.save(caseRecord);
        }

        return caseResponseMapper.toReviewDecisionResponse(savedDecision);
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }

        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
