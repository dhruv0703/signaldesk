package com.example.signaldesk.service;

import com.example.signaldesk.dto.request.ReviewDecisionRequest;
import com.example.signaldesk.dto.response.ReviewDecisionResponse;
import java.util.UUID;

public interface ReviewService {

    ReviewDecisionResponse submitReviewDecision(UUID caseId, ReviewDecisionRequest request);
}
