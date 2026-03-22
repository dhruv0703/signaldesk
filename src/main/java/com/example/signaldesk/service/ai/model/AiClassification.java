package com.example.signaldesk.service.ai.model;

import com.example.signaldesk.enums.CaseCategory;

public record AiClassification(
        CaseCategory category,
        int selectedKeywordHits,
        int matchedCategories
) {
}
