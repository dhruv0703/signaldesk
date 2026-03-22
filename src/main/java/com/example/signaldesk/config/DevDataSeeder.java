package com.example.signaldesk.config;

import com.example.signaldesk.dto.request.SubmitCaseRequest;
import com.example.signaldesk.entity.CaseRecord;
import com.example.signaldesk.enums.CaseSource;
import com.example.signaldesk.repository.CaseRecordRepository;
import com.example.signaldesk.service.AnalysisOrchestratorService;
import com.example.signaldesk.service.IntakeService;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("dev")
@RequiredArgsConstructor
@ConditionalOnProperty(name = "signaldesk.seed.enabled", havingValue = "true")
public class DevDataSeeder implements CommandLineRunner {

    private static final Logger log = LoggerFactory.getLogger(DevDataSeeder.class);

    private final CaseRecordRepository caseRecordRepository;
    private final IntakeService intakeService;
    private final AnalysisOrchestratorService analysisOrchestratorService;

    @Override
    public void run(String... args) {
        if (caseRecordRepository.count() > 0) {
            log.info("Skipping development seed because case data already exists.");
            return;
        }

        for (SubmitCaseRequest request : sampleCases()) {
            CaseRecord caseRecord = intakeService.createCase(request);
            analysisOrchestratorService.runAnalysis(caseRecord.getId());
        }

        log.info("Seeded {} sample SignalDesk cases.", sampleCases().size());
    }

    private List<SubmitCaseRequest> sampleCases() {
        return List.of(
                SubmitCaseRequest.builder()
                        .source(CaseSource.EMAIL)
                        .rawText("Customer says the payment failed twice for the same invoice, finance told them to retry later, and they want a refund if this is not fixed today.")
                        .build(),
                SubmitCaseRequest.builder()
                        .source(CaseSource.CHAT)
                        .rawText("User cannot sign in after password reset, access is still blocked, and they need login help before their morning shift starts.")
                        .build(),
                SubmitCaseRequest.builder()
                        .source(CaseSource.API)
                        .rawText("Operations reports the dashboard is down and the service is unavailable across multiple regions. Engineering suspects an active incident and customers are escalating.")
                        .build(),
                SubmitCaseRequest.builder()
                        .source(CaseSource.PORTAL)
                        .rawText("Enterprise customer is disappointed after repeated billing confusion and says they are threatening to cancel unless someone senior responds today.")
                        .build(),
                SubmitCaseRequest.builder()
                        .source(CaseSource.MANUAL)
                        .rawText("A team member may have sent sensitive account details to the wrong client. There are concerns about exposed data, compliance review, and possible legal follow-up.")
                        .build()
        );
    }
}
