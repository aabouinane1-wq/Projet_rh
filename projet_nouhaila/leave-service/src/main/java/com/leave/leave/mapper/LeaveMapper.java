package com.leave.leave.mapper;

import com.leave.leave.dto.EmployeeDTO;
import com.leave.leave.dto.LeaveCreateRequest;
import com.leave.leave.dto.LeaveResponse;
import com.leave.leave.entity.LeaveRequest;
import com.leave.leave.model.LeaveStatus;

/**
 * Mapper for converting between LeaveRequest entity and DTOs.
 */
public class LeaveMapper {

    private LeaveMapper() {
        // Private constructor to prevent instantiation
    }

    public static LeaveRequest toEntity(LeaveCreateRequest dto) {
        return LeaveRequest.builder()
                .employeeId(dto.getEmployeeId())
                .startDate(dto.getStartDate())
                .endDate(dto.getEndDate())
                .type(dto.getType())
                .reason(dto.getReason())
                .status(LeaveStatus.PENDING)
                .build();
    }

    public static LeaveResponse toResponse(LeaveRequest entity) {
        return LeaveResponse.builder()
                .id(entity.getId())
                .employeeId(entity.getEmployeeId())
                .startDate(entity.getStartDate())
                .endDate(entity.getEndDate())
                .type(entity.getType())
                .reason(entity.getReason())
                .status(entity.getStatus())
                .build();
    }

    /**
     * Converts entity to response with employee name enrichment.
     */
    public static LeaveResponse toResponse(LeaveRequest entity, EmployeeDTO employee) {
        return LeaveResponse.builder()
                .id(entity.getId())
                .employeeId(entity.getEmployeeId())
                .employeeName(employee != null ? employee.getFullName() : null)
                .startDate(entity.getStartDate())
                .endDate(entity.getEndDate())
                .type(entity.getType())
                .reason(entity.getReason())
                .status(entity.getStatus())
                .build();
    }

    /**
     * Converts entity to response with employee name and AI priority enrichment.
     * Used for pending leave requests that need AI recommendation.
     */
    public static LeaveResponse toResponse(LeaveRequest entity, EmployeeDTO employee, String priority) {
        return LeaveResponse.builder()
                .id(entity.getId())
                .employeeId(entity.getEmployeeId())
                .employeeName(employee != null ? employee.getFullName() : null)
                .startDate(entity.getStartDate())
                .endDate(entity.getEndDate())
                .type(entity.getType())
                .reason(entity.getReason())
                .status(entity.getStatus())
                .priority(priority)
                .build();
    }

    public static void updateEntity(LeaveRequest entity, LeaveCreateRequest dto) {
        entity.setStartDate(dto.getStartDate());
        entity.setEndDate(dto.getEndDate());
        entity.setType(dto.getType());
        entity.setReason(dto.getReason());
    }
}
