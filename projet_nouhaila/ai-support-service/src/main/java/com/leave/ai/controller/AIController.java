package com.leave.ai.controller;

import com.leave.ai.dto.AIRecommendationResponse;
import com.leave.ai.service.IAIService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller for AI recommendation operations.
 * Provides priority scoring for HR decision support.
 */
@RestController
@RequestMapping("/ai")
@RequiredArgsConstructor
@Slf4j
public class AIController {

    private final IAIService aiService;

    /**
     * Returns the AI-calculated priority recommendation for an employee.
     * Called by leave-service to enrich pending leave requests with priority.
     *
     * @param employeeId the employee ID to evaluate
     * @return AIRecommendationResponse with priority (HAUTE/NEUTRE/BASSE) and reason
     */
    @GetMapping("/recommendation/{employeeId}")
    public ResponseEntity<AIRecommendationResponse> getRecommendation(@PathVariable Long employeeId) {
        log.info("AI recommendation requested for employee id {}", employeeId);
        AIRecommendationResponse recommendation = aiService.getRecommendation(employeeId);
        return ResponseEntity.ok(recommendation);
    }
}
