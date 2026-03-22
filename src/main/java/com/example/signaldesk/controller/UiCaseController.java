package com.example.signaldesk.controller;

import com.example.signaldesk.dto.request.ReviewDecisionRequest;
import com.example.signaldesk.dto.request.SubmitCaseRequest;
import com.example.signaldesk.dto.response.CaseDetailsResponse;
import com.example.signaldesk.enums.CaseSource;
import com.example.signaldesk.service.AnalysisOrchestratorService;
import com.example.signaldesk.service.CaseService;
import com.example.signaldesk.service.IntakeService;
import com.example.signaldesk.service.ReviewService;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/ui/cases")
@RequiredArgsConstructor
public class UiCaseController {

    private static final List<CaseSource> CASE_SOURCES = List.of(CaseSource.values());

    private final IntakeService intakeService;
    private final AnalysisOrchestratorService analysisOrchestratorService;
    private final CaseService caseService;
    private final ReviewService reviewService;

    @GetMapping("/new")
    public String newCasePage(Model model) {
        if (!model.containsAttribute("submitCaseRequest")) {
            model.addAttribute("submitCaseRequest", new SubmitCaseRequest());
        }
        populateNewCaseModel(model);
        return "cases/new";
    }

    @PostMapping
    public String submitCase(
            @Valid @ModelAttribute SubmitCaseRequest submitCaseRequest,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            populateNewCaseModel(model);
            return "cases/new";
        }

        UUID caseId = intakeService.createCase(submitCaseRequest).getId();
        analysisOrchestratorService.runAnalysisAsync(caseId);
        redirectAttributes.addFlashAttribute("flashMessage", "Case submitted and analysis started.");
        return "redirect:/ui/cases/" + caseId;
    }

    @GetMapping("/{id}")
    public String caseDetailsPage(@PathVariable UUID id, Model model) {
        populateCaseDetailsModel(id, model);
        return "cases/details";
    }

    @PostMapping("/{id}/review")
    public String submitReview(
            @PathVariable UUID id,
            @Valid @ModelAttribute ReviewDecisionRequest reviewDecisionRequest,
            BindingResult bindingResult,
            Model model,
            RedirectAttributes redirectAttributes
    ) {
        if (bindingResult.hasErrors()) {
            populateCaseDetailsModel(id, model);
            return "cases/details";
        }

        reviewService.submitReviewDecision(id, reviewDecisionRequest);
        redirectAttributes.addFlashAttribute("flashMessage", "Review decision saved.");
        return "redirect:/ui/cases/" + id;
    }

    private void populateNewCaseModel(Model model) {
        model.addAttribute("sources", CASE_SOURCES);
    }

    private void populateCaseDetailsModel(UUID id, Model model) {
        CaseDetailsResponse caseDetails = caseService.getCaseDetails(id);
        model.addAttribute("caseDetails", caseDetails);
        if (!model.containsAttribute("reviewDecisionRequest")) {
            model.addAttribute("reviewDecisionRequest", defaultReviewForm(caseDetails));
        }
    }

    private ReviewDecisionRequest defaultReviewForm(CaseDetailsResponse caseDetails) {
        if (caseDetails.getReviewDecision() != null) {
            return ReviewDecisionRequest.builder()
                    .approved(caseDetails.getReviewDecision().getApproved())
                    .finalPriority(caseDetails.getReviewDecision().getFinalPriority())
                    .finalOwner(caseDetails.getReviewDecision().getFinalOwner())
                    .editedReply(caseDetails.getReviewDecision().getEditedReply())
                    .reviewerNotes(caseDetails.getReviewDecision().getReviewerNotes())
                    .build();
        }

        return ReviewDecisionRequest.builder()
                .approved(Boolean.FALSE)
                .finalPriority(caseDetails.getAnalysisResult() == null ? null : caseDetails.getAnalysisResult().getPriority())
                .finalOwner(caseDetails.getAnalysisResult() == null ? null : caseDetails.getAnalysisResult().getSuggestedOwner())
                .editedReply(caseDetails.getAnalysisResult() == null ? null : caseDetails.getAnalysisResult().getDraftReply())
                .build();
    }
}
