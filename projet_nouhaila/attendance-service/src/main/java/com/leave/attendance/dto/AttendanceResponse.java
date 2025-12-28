package com.leave.attendance.dto;

import com.leave.attendance.model.AttendanceType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Response DTO for attendance record data.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttendanceResponse {

    private Long id;
    private Long employeeId;
    private LocalDate date;
    private AttendanceType type;
    private Integer durationMinutes;
    private String justification;
}
