package com.example.signaldesk.service.ai;

import com.example.signaldesk.enums.CaseCategory;
import com.example.signaldesk.enums.PriorityLevel;
import com.example.signaldesk.exception.BadRequestException;
import com.example.signaldesk.service.ai.model.AiClassification;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Component;

@Component
public class HeuristicAiAnalysisProvider implements AiAnalysisProvider {

    private static final Map<CaseCategory, List<String>> CATEGORY_KEYWORDS = new LinkedHashMap<>();

    static {
        CATEGORY_KEYWORDS.put(CaseCategory.BILLING, List.of("payment", "invoice", "billing", "refund"));
        CATEGORY_KEYWORDS.put(CaseCategory.ACCOUNT_ACCESS, List.of("login", "password", "access", "sign in"));
        CATEGORY_KEYWORDS.put(CaseCategory.INCIDENT, List.of("outage", "down", "unavailable", "incident"));
        CATEGORY_KEYWORDS.put(CaseCategory.RETENTION, List.of("cancel", "churn", "leaving", "disappointed"));
        CATEGORY_KEYWORDS.put(CaseCategory.COMPLIANCE, List.of("exposed", "leaked", "wrong client", "compliance", "legal"));
    }

    @Override
    public String summarize(String rawText) {
        String normalized = normalize(rawText);
        if (normalized.length() <= 180) {
            return normalized;
        }
        return normalized.substring(0, 177).trim() + "...";
    }

    @Override
    public AiClassification classify(String rawText) {
        String normalized = normalize(rawText).toLowerCase();

        CaseCategory category = CaseCategory.GENERAL;
        int selectedKeywordHits = 0;
        int matchedCategories = 0;

        for (Map.Entry<CaseCategory, List<String>> entry : CATEGORY_KEYWORDS.entrySet()) {
            int keywordHits = countMatches(normalized, entry.getValue());
            if (keywordHits > 0) {
                matchedCategories++;
                if (category == CaseCategory.GENERAL) {
                    category = entry.getKey();
                    selectedKeywordHits = keywordHits;
                }
            }
        }

        return new AiClassification(category, selectedKeywordHits, matchedCategories);
    }

    @Override
    public String suggestActions(CaseCategory category, PriorityLevel priority, String suggestedOwner) {
        List<String> actions = List.of(
                categorySpecificAction(category),
                "Route the case to " + suggestedOwner + " with the analysis summary and supporting context.",
                prioritySpecificAction(priority)
        );

        return actions.stream()
                .map(action -> "- " + action)
                .reduce((left, right) -> left + "\n" + right)
                .orElse("");
    }

    @Override
    public String draftReply(CaseCategory category, PriorityLevel priority) {
        String opening = switch (category) {
            case BILLING -> "Thank you for flagging the billing issue. We are reviewing the payment details with the appropriate team.";
            case ACCOUNT_ACCESS -> "Thank you for reporting the access issue. We are reviewing the account access details with the appropriate team.";
            case INCIDENT -> "Thank you for reporting the service disruption. We are investigating the issue with the appropriate team.";
            case RETENTION -> "Thank you for sharing your concerns. We understand the frustration and are reviewing the situation carefully.";
            case COMPLIANCE -> "Thank you for raising this concern. We are reviewing the matter with the appropriate internal teams.";
            case GENERAL -> "Thank you for reaching out. We are reviewing the details you shared.";
        };

        String statusLine = priority == PriorityLevel.HIGH || priority == PriorityLevel.CRITICAL
                ? "We have escalated this for urgent review and will follow up once we have a verified update."
                : "We are reviewing the details and will follow up once our assessment is complete.";

        return opening + " " + statusLine + " Thank you for your patience.";
    }

    private String categorySpecificAction(CaseCategory category) {
        return switch (category) {
            case BILLING -> "Review payment attempts and confirm whether billing correction or retry guidance is needed.";
            case ACCOUNT_ACCESS -> "Validate account access signals and prepare the safest supported recovery path.";
            case INCIDENT -> "Check current platform health indicators and confirm whether an active incident is in progress.";
            case RETENTION -> "Review the customer history and prepare a retention-safe response with clear next steps.";
            case COMPLIANCE -> "Preserve the relevant details and route the case for compliance and legal review.";
            case GENERAL -> "Review the request manually and confirm the correct handling path.";
        };
    }

    private String prioritySpecificAction(PriorityLevel priority) {
        return switch (priority) {
            case LOW -> "Respond in the normal queue and confirm the next update window.";
            case MEDIUM -> "Prioritize within the current shift and verify the next action before replying.";
            case HIGH -> "Escalate to the assigned team promptly and provide a same-day update plan.";
            case CRITICAL -> "Escalate now to the on-call lead and begin immediate triage right away.";
        };
    }

    private int countMatches(String text, List<String> keywords) {
        int matches = 0;
        for (String keyword : keywords) {
            if (text.contains(keyword)) {
                matches++;
            }
        }
        return matches;
    }

    private String normalize(String rawText) {
        if (rawText == null || rawText.isBlank()) {
            throw new BadRequestException("Case text is required for AI analysis.");
        }
        return rawText.replaceAll("\\s+", " ").trim();
    }
}
