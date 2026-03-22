package com.example.signaldesk.service.impl;

import com.example.signaldesk.entity.CaseRecord;
import com.example.signaldesk.enums.CaseCategory;
import com.example.signaldesk.exception.BadRequestException;
import com.example.signaldesk.service.ai.AiAnalysisProvider;
import com.example.signaldesk.service.ai.model.AiClassification;
import com.example.signaldesk.service.ClassificationService;
import com.example.signaldesk.service.model.ClassificationResult;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ClassificationServiceImpl implements ClassificationService {

    private final AiAnalysisProvider aiAnalysisProvider;

    @Override
    public ClassificationResult classify(CaseRecord caseRecord) {
        String text = normalizedText(caseRecord);
        String summary = aiAnalysisProvider.summarize(caseRecord.getRawText());
        AiClassification aiClassification = aiAnalysisProvider.classify(caseRecord.getRawText());

        int confidenceScore = calculateConfidence(
                aiClassification.category(),
                aiClassification.selectedKeywordHits(),
                aiClassification.matchedCategories(),
                text.length()
        );
        return new ClassificationResult(summary, aiClassification.category(), confidenceScore);
    }

    private int calculateConfidence(
            CaseCategory category,
            int selectedKeywordHits,
            int matchedCategories,
            int textLength
    ) {
        int confidenceScore;
        if (category == CaseCategory.GENERAL) {
            confidenceScore = 45;
        } else {
            confidenceScore = 70 + Math.min(selectedKeywordHits, 3) * 8;
        }

        if (matchedCategories > 1) {
            confidenceScore -= 15;
        }
        if (textLength < 40) {
            confidenceScore -= 10;
        }

        return Math.max(30, Math.min(confidenceScore, 95));
    }

    private String normalizedText(CaseRecord caseRecord) {
        if (caseRecord == null || caseRecord.getRawText() == null || caseRecord.getRawText().isBlank()) {
            throw new BadRequestException("Case text is required for classification.");
        }
        return caseRecord.getRawText().toLowerCase().replaceAll("\\s+", " ").trim();
    }
}
