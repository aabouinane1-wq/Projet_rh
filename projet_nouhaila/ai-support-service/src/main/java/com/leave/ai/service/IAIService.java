package com.leave.ai.service;

import com.leave.ai.dto.AIRecommendationResponse;

/**
 * Service interface for AI recommendation operations.
 */
public interface IAIService {

    /**
     * Calculates the priority recommendation for an employee.
     * Uses attendance data to determine risk level.
     *
     * @param employeeId the employee ID to evaluate
     * @return AIRecommendationResponse with priority and reason
     */
    AIRecommendationResponse getRecommendation(Long employeeId);
}
