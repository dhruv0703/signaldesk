package com.example.signaldesk.service.model;

public record OwnerRecommendation(
        String suggestedOwner,
        int confidenceScore
) {
}
