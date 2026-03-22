package com.example.signaldesk.controller;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.signaldesk.dto.response.ReviewDecisionResponse;
import com.example.signaldesk.enums.PriorityLevel;
import com.example.signaldesk.exception.GlobalExceptionHandler;
import com.example.signaldesk.service.ReviewService;
import java.time.Instant;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(ReviewController.class)
@Import(GlobalExceptionHandler.class)
class ReviewControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ReviewService reviewService;

    @Test
    void submitReviewDecisionShouldReturnSavedReview() throws Exception {
        UUID caseId = UUID.randomUUID();
        UUID reviewId = UUID.randomUUID();
        Instant reviewedAt = Instant.parse("2026-03-22T18:30:00Z");

        ReviewDecisionResponse response = ReviewDecisionResponse.builder()
                .id(reviewId)
                .approved(true)
                .finalPriority(PriorityLevel.HIGH)
                .finalOwner("Billing Ops")
                .editedReply("We have escalated your billing issue for urgent review.")
                .reviewerNotes("Approved with revised owner and reply.")
                .reviewedAt(reviewedAt)
                .build();

        when(reviewService.submitReviewDecision(eq(caseId), org.mockito.ArgumentMatchers.any()))
                .thenReturn(response);

        mockMvc.perform(post("/api/cases/{id}/review", caseId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "approved": true,
                                  "finalPriority": "HIGH",
                                  "finalOwner": "Billing Ops",
                                  "editedReply": "We have escalated your billing issue for urgent review.",
                                  "reviewerNotes": "Approved with revised owner and reply."
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(reviewId.toString()))
                .andExpect(jsonPath("$.approved").value(true))
                .andExpect(jsonPath("$.finalPriority").value("HIGH"))
                .andExpect(jsonPath("$.finalOwner").value("Billing Ops"))
                .andExpect(jsonPath("$.reviewedAt").value(reviewedAt.toString()));
    }
}
