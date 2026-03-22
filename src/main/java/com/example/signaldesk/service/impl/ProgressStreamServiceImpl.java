package com.example.signaldesk.service.impl;

import com.example.signaldesk.dto.response.ProgressEventResponse;
import com.example.signaldesk.enums.AnalysisStage;
import com.example.signaldesk.service.ProgressStreamService;
import java.io.IOException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@Service
public class ProgressStreamServiceImpl implements ProgressStreamService {

    private static final long EMITTER_TIMEOUT_MS = 30 * 60 * 1000L;

    private final ConcurrentHashMap<UUID, CopyOnWriteArrayList<SseEmitter>> emittersByCaseId = new ConcurrentHashMap<>();

    @Override
    public SseEmitter subscribe(UUID caseId) {
        SseEmitter emitter = new SseEmitter(EMITTER_TIMEOUT_MS);
        emittersByCaseId.computeIfAbsent(caseId, ignored -> new CopyOnWriteArrayList<>()).add(emitter);

        emitter.onCompletion(() -> removeEmitter(caseId, emitter));
        emitter.onTimeout(() -> {
            removeEmitter(caseId, emitter);
            safelyComplete(emitter);
        });
        emitter.onError(error -> removeEmitter(caseId, emitter));

        return emitter;
    }

    @Override
    public void publishUpdate(UUID caseId, AnalysisStage stage, String message) {
        sendEvent(caseId, "progress", buildEvent(caseId, stage, message));
    }

    @Override
    public void publishError(UUID caseId, AnalysisStage stage, String message) {
        sendEvent(caseId, "error", buildEvent(caseId, stage, message));
    }

    @Override
    public void complete(UUID caseId) {
        List<SseEmitter> emitters = emittersByCaseId.remove(caseId);
        if (emitters == null) {
            return;
        }

        for (SseEmitter emitter : emitters) {
            safelyComplete(emitter);
        }
    }

    private ProgressEventResponse buildEvent(UUID caseId, AnalysisStage stage, String message) {
        return ProgressEventResponse.builder()
                .caseId(caseId)
                .stage(stage)
                .message(message)
                .timestamp(Instant.now())
                .build();
    }

    private void sendEvent(UUID caseId, String eventName, ProgressEventResponse event) {
        List<SseEmitter> emitters = emittersByCaseId.get(caseId);
        if (emitters == null || emitters.isEmpty()) {
            return;
        }

        for (SseEmitter emitter : emitters) {
            try {
                emitter.send(SseEmitter.event()
                        .name(eventName)
                        .data(event));
            } catch (IOException | IllegalStateException exception) {
                removeEmitter(caseId, emitter);
                safelyCompleteWithError(emitter, exception);
            }
        }
    }

    private void removeEmitter(UUID caseId, SseEmitter emitter) {
        CopyOnWriteArrayList<SseEmitter> emitters = emittersByCaseId.get(caseId);
        if (emitters == null) {
            return;
        }

        emitters.remove(emitter);
        if (emitters.isEmpty()) {
            emittersByCaseId.remove(caseId, emitters);
        }
    }

    private void safelyCompleteWithError(SseEmitter emitter, Exception exception) {
        try {
            emitter.completeWithError(exception);
        } catch (IllegalStateException ignored) {
            safelyComplete(emitter);
        }
    }

    private void safelyComplete(SseEmitter emitter) {
        try {
            emitter.complete();
        } catch (IllegalStateException ignored) {
            // The emitter may already be closed by the container or client.
        }
    }
}
