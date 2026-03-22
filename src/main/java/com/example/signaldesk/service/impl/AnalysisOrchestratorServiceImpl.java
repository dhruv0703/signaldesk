package com.example.signaldesk.service.impl;

import com.example.signaldesk.entity.AnalysisResult;
import com.example.signaldesk.entity.CaseRecord;
import com.example.signaldesk.enums.AnalysisStage;
import com.example.signaldesk.enums.AuditSeverity;
import com.example.signaldesk.enums.CaseStatus;
import com.example.signaldesk.exception.BadRequestException;
import com.example.signaldesk.exception.ResourceNotFoundException;
import com.example.signaldesk.repository.AnalysisResultRepository;
import com.example.signaldesk.repository.CaseRecordRepository;
import com.example.signaldesk.service.AnalysisOrchestratorService;
import com.example.signaldesk.service.AuditService;
import com.example.signaldesk.service.ClassificationService;
import com.example.signaldesk.service.DraftReplyService;
import com.example.signaldesk.service.OwnerRecommendationService;
import com.example.signaldesk.service.PriorityService;
import com.example.signaldesk.service.ProgressStreamService;
import com.example.signaldesk.service.ai.AiAnalysisProvider;
import com.example.signaldesk.service.model.ClassificationResult;
import com.example.signaldesk.service.model.DraftReplyResult;
import com.example.signaldesk.service.model.OwnerRecommendation;
import com.example.signaldesk.service.model.PipelineContext;
import com.example.signaldesk.service.model.PriorityAssessment;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AnalysisOrchestratorServiceImpl implements AnalysisOrchestratorService {

    private static final Logger log = LoggerFactory.getLogger(AnalysisOrchestratorServiceImpl.class);

    private final CaseRecordRepository caseRecordRepository;
    private final AnalysisResultRepository analysisResultRepository;
    private final ClassificationService classificationService;
    private final PriorityService priorityService;
    private final OwnerRecommendationService ownerRecommendationService;
    private final DraftReplyService draftReplyService;
    private final AuditService auditService;
    private final ProgressStreamService progressStreamService;
    private final AiAnalysisProvider aiAnalysisProvider;

    @Override
    @Async("analysisTaskExecutor")
    public CompletableFuture<Void> runAnalysisAsync(UUID caseId) {
        try {
            runAnalysis(caseId);
        } catch (RuntimeException exception) {
            log.error("Analysis failed for case {}", caseId, exception);
        }

        return CompletableFuture.completedFuture(null);
    }

    @Override
    public AnalysisResult runAnalysis(UUID caseId) {
        PipelineContext context = null;
        AnalysisStage currentStage = AnalysisStage.INTAKE;

        try {
            context = initializeContext(caseId);
            markCaseInProgress(context);

            currentStage = AnalysisStage.CLASSIFICATION;
            runClassificationStage(context);

            currentStage = AnalysisStage.PRIORITY_SCORING;
            runPriorityStage(context);

            currentStage = AnalysisStage.OWNER_RECOMMENDATION;
            runOwnerRecommendationStage(context);

            currentStage = AnalysisStage.DRAFT_GENERATION;
            runDraftReplyStage(context);

            buildSuggestedActions(context);
            persistAnalysisResult(context);

            currentStage = AnalysisStage.AUDIT;
            runAuditStage(context);

            currentStage = AnalysisStage.COMPLETED;
            markCaseAnalyzed(context);
            progressStreamService.complete(caseId);

            return context.getAnalysisResult();
        } catch (RuntimeException exception) {
            markCaseFailed(context);
            progressStreamService.publishError(caseId, currentStage, "Analysis failed: " + exception.getMessage());
            progressStreamService.complete(caseId);
            throw exception;
        }
    }

    private PipelineContext initializeContext(UUID caseId) {
        if (caseId == null) {
            throw new BadRequestException("Case id is required.");
        }

        CaseRecord caseRecord = caseRecordRepository.findById(caseId)
                .orElseThrow(() -> new ResourceNotFoundException("Case not found for id: " + caseId));

        return PipelineContext.builder()
                .caseRecord(caseRecord)
                .build();
    }

    private void markCaseInProgress(PipelineContext context) {
        context.getCaseRecord().setStatus(CaseStatus.IN_PROGRESS);
        caseRecordRepository.save(context.getCaseRecord());
        recordProgress(context, AnalysisStage.INTAKE, "Case marked as IN_PROGRESS.");
    }

    private void runClassificationStage(PipelineContext context) {
        ClassificationResult classificationResult = classificationService.classify(context.getCaseRecord());
        context.setClassificationResult(classificationResult);

        recordProgress(
                context,
                AnalysisStage.CLASSIFICATION,
                "Category inferred as " + classificationResult.category() + "."
        );
    }

    private void runPriorityStage(PipelineContext context) {
        PriorityAssessment priorityAssessment = priorityService.assessPriority(
                context.getCaseRecord(),
                context.getClassificationResult()
        );
        context.setPriorityAssessment(priorityAssessment);

        recordProgress(
                context,
                AnalysisStage.PRIORITY_SCORING,
                "Priority set to " + priorityAssessment.priority()
                        + " with risk score " + priorityAssessment.riskScore() + "."
        );
    }

    private void runOwnerRecommendationStage(PipelineContext context) {
        OwnerRecommendation ownerRecommendation = ownerRecommendationService.recommendOwner(
                context.getCaseRecord(),
                context.getClassificationResult(),
                context.getPriorityAssessment()
        );
        context.setOwnerRecommendation(ownerRecommendation);

        recordProgress(
                context,
                AnalysisStage.OWNER_RECOMMENDATION,
                "Suggested owner is " + ownerRecommendation.suggestedOwner() + "."
        );
    }

    private void runDraftReplyStage(PipelineContext context) {
        DraftReplyResult draftReplyResult = draftReplyService.generateDraftReply(
                context.getCaseRecord(),
                context.getClassificationResult(),
                context.getPriorityAssessment(),
                context.getOwnerRecommendation()
        );
        context.setDraftReplyResult(draftReplyResult);

        recordProgress(context, AnalysisStage.DRAFT_GENERATION, "Draft reply generated.");
    }

    private void buildSuggestedActions(PipelineContext context) {
        context.setSuggestedActions(aiAnalysisProvider.suggestActions(
                context.getClassificationResult().category(),
                context.getPriorityAssessment().priority(),
                context.getOwnerRecommendation().suggestedOwner()
        ));
    }

    private void persistAnalysisResult(PipelineContext context) {
        AnalysisResult analysisResult = analysisResultRepository.findByCaseRecordId(context.getCaseRecord().getId())
                .orElseGet(() -> AnalysisResult.builder()
                        .caseRecord(context.getCaseRecord())
                        .build());

        analysisResult.setSummary(context.getClassificationResult().summary());
        analysisResult.setCategory(context.getClassificationResult().category());
        analysisResult.setPriority(context.getPriorityAssessment().priority());
        analysisResult.setRiskScore(context.getPriorityAssessment().riskScore());
        analysisResult.setSuggestedOwner(context.getOwnerRecommendation().suggestedOwner());
        analysisResult.setSuggestedActions(context.getSuggestedActions());
        analysisResult.setDraftReply(context.getDraftReplyResult().draftReply());
        analysisResult.setConfidenceScore(calculateOverallConfidence(context));

        context.setAnalysisResult(analysisResultRepository.save(analysisResult));
    }

    private void runAuditStage(PipelineContext context) {
        context.setAuditLogs(auditService.generateAuditLogs(context.getCaseRecord(), context.getAnalysisResult()));
        recordProgress(
                context,
                AnalysisStage.AUDIT,
                "Audit checks completed with " + countWarnings(context) + " warning(s)."
        );
    }

    private void markCaseAnalyzed(PipelineContext context) {
        context.getCaseRecord().setStatus(CaseStatus.ANALYZED);
        caseRecordRepository.save(context.getCaseRecord());
        recordProgress(context, AnalysisStage.COMPLETED, "Analysis completed and persisted.");
    }

    private void markCaseFailed(PipelineContext context) {
        if (context == null || context.getCaseRecord() == null) {
            return;
        }

        context.getCaseRecord().setStatus(CaseStatus.FAILED);
        caseRecordRepository.save(context.getCaseRecord());
    }

    private void recordProgress(PipelineContext context, AnalysisStage stage, String message) {
        auditService.recordStageLog(context.getCaseRecord(), stage, message, AuditSeverity.INFO);
        progressStreamService.publishUpdate(context.getCaseRecord().getId(), stage, message);
    }

    private int calculateOverallConfidence(PipelineContext context) {
        double average = (
                context.getClassificationResult().confidenceScore()
                        + context.getPriorityAssessment().confidenceScore()
                        + context.getOwnerRecommendation().confidenceScore()
                        + context.getDraftReplyResult().confidenceScore()
        ) / 4.0;

        return (int) Math.round(average);
    }

    private long countWarnings(PipelineContext context) {
        return context.getAuditLogs()
                .stream()
                .filter(log -> log.getSeverity() == AuditSeverity.WARNING)
                .count();
    }
}
