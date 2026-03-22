package com.example.signaldesk.entity;

import com.example.signaldesk.enums.PriorityLevel;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

@Entity
@Table(name = "review_decisions")
@Getter
@Setter
@Builder
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = "caseRecord")
public class ReviewDecision {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @EqualsAndHashCode.Include
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "case_record_id", nullable = false, unique = true)
    private CaseRecord caseRecord;

    @Column(nullable = false)
    private Boolean approved;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private PriorityLevel finalPriority;

    @Column(length = 100)
    private String finalOwner;

    @Column(columnDefinition = "TEXT")
    private String editedReply;

    @Column(columnDefinition = "TEXT")
    private String reviewerNotes;

    @Column(nullable = false)
    private Instant reviewedAt;

    @PrePersist
    @PreUpdate
    void touchReviewedAt() {
        reviewedAt = Instant.now();
    }
}
