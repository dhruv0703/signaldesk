package com.example.signaldesk.repository;

import com.example.signaldesk.entity.AnalysisResult;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AnalysisResultRepository extends JpaRepository<AnalysisResult, UUID> {

    Optional<AnalysisResult> findByCaseRecordId(UUID caseRecordId);
}
