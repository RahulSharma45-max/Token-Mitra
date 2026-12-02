package com.tokenledger.usage.controller;

import com.tokenledger.usage.entity.AIUsageRecord;
import com.tokenledger.usage.repository.AIUsageRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import com.tokenledger.usage.dto.AIModelUsageSummaryResponse;
import com.tokenledger.usage.dto.AIUsageSummaryResponse;
import com.tokenledger.usage.service.AIUsageService;

@RestController
@RequestMapping("/api/v1/usage")
public class AIUsageController {

    private final AIUsageRepository aiUsageRepository;
    private final AIUsageService aiUsageService;

    public AIUsageController(
        AIUsageRepository aiUsageRepository,
        AIUsageService aiUsageService
) {
    this.aiUsageRepository = aiUsageRepository;
    this.aiUsageService = aiUsageService;
}

    @GetMapping
    public ResponseEntity<List<AIUsageRecord>> getUsage(
            @RequestParam Long organizationId
    ) {
        List<AIUsageRecord> records =
                aiUsageRepository.findByOrganizationId(organizationId);

        return ResponseEntity.ok(records);
    }
    @GetMapping("/summary")
public ResponseEntity<AIUsageSummaryResponse> getUsageSummary(
        @RequestParam Long organizationId
) {
    AIUsageSummaryResponse summary =
            aiUsageService.getUsageSummary(organizationId);

    return ResponseEntity.ok(summary);
}
@GetMapping("/models")
public ResponseEntity<List<AIModelUsageSummaryResponse>> getModelUsageSummary(
        @RequestParam Long organizationId
) {
    List<AIModelUsageSummaryResponse> summary =
            aiUsageService.getModelUsageSummary(organizationId);

    return ResponseEntity.ok(summary);
}
}