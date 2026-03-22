package com.example.signaldesk.service.ai;

import com.example.signaldesk.enums.CaseCategory;
import com.example.signaldesk.enums.PriorityLevel;
import com.example.signaldesk.service.ai.model.AiClassification;

public interface AiAnalysisProvider {

    String summarize(String rawText);

    AiClassification classify(String rawText);

    String suggestActions(CaseCategory category, PriorityLevel priority, String suggestedOwner);

    String draftReply(CaseCategory category, PriorityLevel priority);
}
