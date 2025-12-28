package com.leave.attendance.mapper;

import com.leave.attendance.dto.AttendanceCreateRequest;
import com.leave.attendance.dto.AttendanceResponse;
import com.leave.attendance.entity.AttendanceRecord;

/**
 * Mapper for converting between AttendanceRecord entity and DTOs.
 */
public class AttendanceMapper {

    private AttendanceMapper() {
        // Private constructor to prevent instantiation
    }

    public static AttendanceRecord toEntity(AttendanceCreateRequest dto) {
        return AttendanceRecord.builder()
                .employeeId(dto.getEmployeeId())
                .date(dto.getDate())
                .type(dto.getType())
                .durationMinutes(dto.getDurationMinutes())
                .justification(dto.getJustification())
                .build();
    }

    public static AttendanceResponse toResponse(AttendanceRecord entity) {
        return AttendanceResponse.builder()
                .id(entity.getId())
                .employeeId(entity.getEmployeeId())
                .date(entity.getDate())
                .type(entity.getType())
                .durationMinutes(entity.getDurationMinutes())
                .justification(entity.getJustification())
                .build();
    }
}
