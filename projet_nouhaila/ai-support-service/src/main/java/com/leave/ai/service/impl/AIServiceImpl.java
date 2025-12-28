package com.leave.ai.service.impl;

import com.leave.ai.dto.AIRecommendationResponse;
import com.leave.ai.dto.AttendanceSummaryDTO;
import com.leave.ai.service.IAIService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

/**
 * Implementation of IAIService.
 * Uses WebClient with @LoadBalanced to call attendance-service
 * and calculate priority score based on attendance data.
 * 
 * SCORING ALGORITHM (Simulation IA):
 * - If (Absences > 2 OR Delays > 5) -> Priority "BASSE" (Risk)
 * - If (Absences == 0 AND Delays == 0) -> Priority "HAUTE" (Exemplary employee)
 * - Otherwise -> Priority "NEUTRE"
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class AIServiceImpl implements IAIService {

    private final WebClient.Builder webClientBuilder;

    // Priority constants
    private static final String PRIORITY_HIGH = "HAUTE";
    private static final String PRIORITY_NEUTRAL = "NEUTRE";
    private static final String PRIORITY_LOW = "BASSE";

    // Thresholds for scoring
    private static final int MAX_ABSENCES_THRESHOLD = 2;
    private static final int MAX_DELAYS_THRESHOLD = 5;

    @Override
    public AIRecommendationResponse getRecommendation(Long employeeId) {
        log.info("Calculating AI recommendation for employee id {}", employeeId);

        // Fetch attendance summary from attendance-service
        AttendanceSummaryDTO summary = getAttendanceSummary(employeeId);

        if (summary == null) {
            log.warn("Could not retrieve attendance summary for employee id {}, defaulting to NEUTRE", employeeId);
            return AIRecommendationResponse.builder()
                    .employeeId(employeeId)
                    .priority(PRIORITY_NEUTRAL)
                    .reason("Aucune donnée d'assiduité disponible pour ce mois")
                    .build();
        }

        // Apply scoring algorithm
        return calculatePriority(employeeId, summary);
    }

    /**
     * Fetches the attendance summary from attendance-service via WebClient.
     */
    private AttendanceSummaryDTO getAttendanceSummary(Long employeeId) {
        log.info("Fetching attendance summary from attendance-service for employee id {}", employeeId);

        try {
            AttendanceSummaryDTO summary = webClientBuilder.build()
                    .get()
                    .uri("http://attendance-service/attendance/employee/{employeeId}/summary", employeeId)
                    .retrieve()
                    .bodyToMono(AttendanceSummaryDTO.class)
                    .block();

            log.debug("Retrieved attendance summary: {} delays, {} absences", 
                    summary != null ? summary.getTotalDelays() : 0,
                    summary != null ? summary.getTotalAbsences() : 0);

            return summary;
        } catch (WebClientResponseException e) {
            log.error("Error fetching attendance summary for employee id {}: {}", employeeId, e.getMessage());
            return null;
        } catch (Exception e) {
            log.error("Unexpected error fetching attendance summary for employee id {}: {}", employeeId, e.getMessage());
            return null;
        }
    }

    /**
     * Applies the AI scoring algorithm to determine priority.
     * 
     * Rules:
     * - If (Absences > 2 OR Delays > 5) -> Priority "BASSE" (Risk)
     * - If (Absences == 0 AND Delays == 0) -> Priority "HAUTE" (Exemplary)
     * - Otherwise -> Priority "NEUTRE"
     */
    private AIRecommendationResponse calculatePriority(Long employeeId, AttendanceSummaryDTO summary) {
        int totalAbsences = summary.getTotalAbsences();
        int totalDelays = summary.getTotalDelays();

        log.info("Calculating priority for employee {}: {} absences, {} delays", 
                employeeId, totalAbsences, totalDelays);

        String priority;
        String reason;

        if (totalAbsences > MAX_ABSENCES_THRESHOLD || totalDelays > MAX_DELAYS_THRESHOLD) {
            // High risk - too many absences or delays
            priority = PRIORITY_LOW;
            reason = String.format("Risque élevé: %d absence(s) et %d retard(s) ce mois-ci", 
                    totalAbsences, totalDelays);
            log.info("Employee {} scored LOW priority: {} absences, {} delays", 
                    employeeId, totalAbsences, totalDelays);
        } else if (totalAbsences == 0 && totalDelays == 0) {
            // Exemplary employee - no absences or delays
            priority = PRIORITY_HIGH;
            reason = "Employé exemplaire: Aucun retard ni absence ce mois-ci";
            log.info("Employee {} scored HIGH priority: perfect attendance", employeeId);
        } else {
            // Neutral - some minor issues
            priority = PRIORITY_NEUTRAL;
            reason = String.format("Assiduité normale: %d absence(s) et %d retard(s) ce mois-ci", 
                    totalAbsences, totalDelays);
            log.info("Employee {} scored NEUTRAL priority: {} absences, {} delays", 
                    employeeId, totalAbsences, totalDelays);
        }

        return AIRecommendationResponse.builder()
                .employeeId(employeeId)
                .priority(priority)
                .reason(reason)
                .build();
    }
}
