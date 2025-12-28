package com.leave.attendance.service;

import com.leave.attendance.dto.AttendanceCreateRequest;
import com.leave.attendance.dto.AttendanceResponse;
import com.leave.attendance.dto.AttendanceSummaryDTO;

import java.util.List;

/**
 * Service interface for attendance operations.
 */
public interface IAttendanceService {

    /**
     * Creates a new attendance record (RH action).
     */
    AttendanceResponse createAttendanceRecord(AttendanceCreateRequest request);

    /**
     * Retrieves attendance records for an employee.
     */
    List<AttendanceResponse> getAttendanceRecordsByEmployeeId(Long employeeId);

    /**
     * Retrieves the attendance summary for the current month.
     * Returns total delays and absences for the AI service.
     */
    AttendanceSummaryDTO getEmployeeSummaryForCurrentMonth(Long employeeId);
}
