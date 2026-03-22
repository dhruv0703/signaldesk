package com.example.signaldesk.service.model;

import com.example.signaldesk.enums.PriorityLevel;

public record PriorityAssessment(
        PriorityLevel priority,
        double riskScore,
        int confidenceScore
) {
}
