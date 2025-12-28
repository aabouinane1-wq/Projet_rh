package com.leave.attendance.service.impl;

import com.leave.attendance.dto.AttendanceCreateRequest;
import com.leave.attendance.dto.AttendanceResponse;
import com.leave.attendance.dto.AttendanceSummaryDTO;
import com.leave.attendance.entity.AttendanceRecord;
import com.leave.attendance.mapper.AttendanceMapper;
import com.leave.attendance.model.AttendanceType;
import com.leave.attendance.repository.AttendanceRecordRepository;
import com.leave.attendance.service.IAttendanceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of IAttendanceService.
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class AttendanceServiceImpl implements IAttendanceService {

    private final AttendanceRecordRepository attendanceRecordRepository;

    @Override
    public AttendanceResponse createAttendanceRecord(AttendanceCreateRequest request) {
        log.info("(RH) Creating attendance record for employee id {} - Type: {}", 
                request.getEmployeeId(), request.getType());

        AttendanceRecord record = AttendanceMapper.toEntity(request);
        AttendanceRecord savedRecord = attendanceRecordRepository.save(record);

        log.info("Attendance record created with id {}", savedRecord.getId());
        return AttendanceMapper.toResponse(savedRecord);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponse> getAttendanceRecordsByEmployeeId(Long employeeId) {
        log.info("Fetching attendance records for employee id {}", employeeId);

        return attendanceRecordRepository.findByEmployeeId(employeeId).stream()
                .map(AttendanceMapper::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * Calculates the attendance summary for the current month.
     * Counts delays (RETARD) and absences (ABSENCE_INJUSTIFIEE) separately.
     */
    @Override
    @Transactional(readOnly = true)
    public AttendanceSummaryDTO getEmployeeSummaryForCurrentMonth(Long employeeId) {
        log.info("Calculating attendance summary for employee id {} for current month", employeeId);

        YearMonth currentMonth = YearMonth.now();
        LocalDate startOfMonth = currentMonth.atDay(1);
        LocalDate endOfMonth = currentMonth.atEndOfMonth();

        int totalDelays = attendanceRecordRepository.countByEmployeeIdAndTypeAndDateBetween(
                employeeId, AttendanceType.RETARD, startOfMonth, endOfMonth);

        int totalAbsences = attendanceRecordRepository.countByEmployeeIdAndTypeAndDateBetween(
                employeeId, AttendanceType.ABSENCE_INJUSTIFIEE, startOfMonth, endOfMonth);

        log.info("Employee {} summary: {} delays, {} absences for {}/{}", 
                employeeId, totalDelays, totalAbsences, currentMonth.getMonthValue(), currentMonth.getYear());

        return AttendanceSummaryDTO.builder()
                .employeeId(employeeId)
                .totalDelays(totalDelays)
                .totalAbsences(totalAbsences)
                .month(currentMonth.getMonthValue())
                .year(currentMonth.getYear())
                .build();
    }
}
