package com.leave.ai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Response DTO for AI recommendation.
 * Contains the priority score and reason for the decision.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AIRecommendationResponse {

    private Long employeeId;
    
    /**
     * Priority level: HAUTE, NEUTRE, or BASSE
     */
    private String priority;
    
    /**
     * Human-readable explanation of the priority decision.
     */
    private String reason;
}
