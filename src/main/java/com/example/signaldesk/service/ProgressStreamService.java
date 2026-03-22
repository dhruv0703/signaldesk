package com.example.signaldesk.service;

import com.example.signaldesk.enums.AnalysisStage;
import java.util.UUID;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

public interface ProgressStreamService {

    SseEmitter subscribe(UUID caseId);

    void publishUpdate(UUID caseId, AnalysisStage stage, String message);

    void publishError(UUID caseId, AnalysisStage stage, String message);

    void complete(UUID caseId);
}
