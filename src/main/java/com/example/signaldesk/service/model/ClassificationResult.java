package com.example.signaldesk.service.model;

import com.example.signaldesk.enums.CaseCategory;

public record ClassificationResult(
        String summary,
        CaseCategory category,
        int confidenceScore
) {
}
