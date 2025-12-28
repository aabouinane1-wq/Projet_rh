package com.leave.attendance.controller;

import com.leave.attendance.dto.AttendanceCreateRequest;
import com.leave.attendance.dto.AttendanceResponse;
import com.leave.attendance.dto.AttendanceSummaryDTO;
import com.leave.attendance.service.IAttendanceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for attendance operations.
 * Used by RH to log incidents and by AI-Service to get summaries.
 */
@RestController
@RequestMapping("/attendance")
@RequiredArgsConstructor
@Slf4j
public class AttendanceController {

    private final IAttendanceService attendanceService;

    // ================== RH ENDPOINTS ==================

    /**
     * (RH) Creates a new attendance incident record.
     */
    @PostMapping
    public ResponseEntity<AttendanceResponse> createAttendanceRecord(
            @Valid @RequestBody AttendanceCreateRequest request) {
        log.info("(RH) Creating attendance record for employee id {}", request.getEmployeeId());
        AttendanceResponse createdRecord = attendanceService.createAttendanceRecord(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdRecord);
    }

    /**
     * Retrieves all attendance records for an employee.
     */
    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<AttendanceResponse>> getAttendanceRecordsByEmployeeId(
            @PathVariable Long employeeId) {
        log.info("Fetching attendance records for employee id {}", employeeId);
        return ResponseEntity.ok(attendanceService.getAttendanceRecordsByEmployeeId(employeeId));
    }

    // ================== AI SERVICE ENDPOINT ==================

    /**
     * Returns the attendance summary for the current month.
     * Called by AI-Support-Service to calculate priority score.
     * 
     * Returns: totalDelays, totalAbsences for the current month.
     */
    @GetMapping("/employee/{employeeId}/summary")
    public ResponseEntity<AttendanceSummaryDTO> getEmployeeSummary(@PathVariable Long employeeId) {
        log.info("Fetching attendance summary for employee id {} (AI-Service call)", employeeId);
        return ResponseEntity.ok(attendanceService.getEmployeeSummaryForCurrentMonth(employeeId));
    }
}
