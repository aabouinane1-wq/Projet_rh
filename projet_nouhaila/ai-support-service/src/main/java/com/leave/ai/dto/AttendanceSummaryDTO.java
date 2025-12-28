package com.leave.ai.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for receiving attendance summary from attendance-service.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttendanceSummaryDTO {

    private Long employeeId;
    private int totalDelays;
    private int totalAbsences;
    private int month;
    private int year;
}
