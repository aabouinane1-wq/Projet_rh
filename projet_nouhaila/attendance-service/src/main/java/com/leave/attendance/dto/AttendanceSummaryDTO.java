package com.leave.attendance.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO containing the attendance summary for an employee for the current month.
 * Used by AI-Service to calculate priority score.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttendanceSummaryDTO {

    private Long employeeId;
    
    /**
     * Total number of delays (RETARD) for the current month.
     */
    private int totalDelays;
    
    /**
     * Total number of unjustified absences (ABSENCE_INJUSTIFIEE) for the current month.
     */
    private int totalAbsences;
    
    /**
     * Month of the summary (1-12).
     */
    private int month;
    
    /**
     * Year of the summary.
     */
    private int year;
}
