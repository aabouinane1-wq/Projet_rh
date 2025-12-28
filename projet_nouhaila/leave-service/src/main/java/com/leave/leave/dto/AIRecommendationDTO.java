package com.leave.leave.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for receiving AI recommendation from ai-support-service.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AIRecommendationDTO {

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
