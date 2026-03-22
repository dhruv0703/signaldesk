package com.example.signaldesk.repository;

import com.example.signaldesk.entity.CaseRecord;
import com.example.signaldesk.enums.CaseStatus;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CaseRecordRepository extends JpaRepository<CaseRecord, UUID> {

    List<CaseRecord> findAllByOrderByCreatedAtDesc();

    List<CaseRecord> findAllByStatusOrderByCreatedAtDesc(CaseStatus status);
}
