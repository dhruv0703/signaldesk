package com.example.signaldesk.repository;

import com.example.signaldesk.entity.ReviewDecision;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReviewDecisionRepository extends JpaRepository<ReviewDecision, UUID> {

    Optional<ReviewDecision> findByCaseRecordId(UUID caseRecordId);
}
