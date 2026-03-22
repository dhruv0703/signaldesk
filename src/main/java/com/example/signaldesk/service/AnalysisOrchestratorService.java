package com.example.signaldesk.service;

import com.example.signaldesk.entity.AnalysisResult;
import java.util.concurrent.CompletableFuture;
import java.util.UUID;

public interface AnalysisOrchestratorService {

    CompletableFuture<Void> runAnalysisAsync(UUID caseId);

    AnalysisResult runAnalysis(UUID caseId);
}
