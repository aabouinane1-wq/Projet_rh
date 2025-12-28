package com.leave.leave.dto;

import com.leave.leave.model.LeaveStatus;
import com.leave.leave.model.LeaveType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Response DTO for leave request data.
 * Contains the employee name enriched via WebClient call to employee-service.
 * Contains the priority enriched via WebClient call to ai-support-service.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveResponse {

    private Long id;
    private Long employeeId;

    /**
     * Employee full name - enriched via WebClient call to employee-service.
     * This field is NOT stored in the database, it's populated at runtime.
     */
    private String employeeName;

    private LocalDate startDate;
    private LocalDate endDate;
    private LeaveType type;
    private String reason;
    private LeaveStatus status;

    /**
     * AI-calculated priority - enriched via WebClient call to ai-support-service.
     * Values: HAUTE, NEUTRE, BASSE
     * This field is NOT stored in the database, it's populated at runtime.
     */
    private String priority;
}
