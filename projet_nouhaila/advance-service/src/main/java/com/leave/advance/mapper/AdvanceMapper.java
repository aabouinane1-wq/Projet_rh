package com.leave.advance.mapper;

import com.leave.advance.dto.AdvanceCreateRequest;
import com.leave.advance.dto.AdvanceResponse;
import com.leave.advance.entity.AdvanceRequest;
import com.leave.advance.model.AdvanceStatus;

import java.time.LocalDate;

/**
 * Mapper for converting between AdvanceRequest entity and DTOs.
 */
public class AdvanceMapper {

    private AdvanceMapper() {
        // Private constructor to prevent instantiation
    }

    public static AdvanceRequest toEntity(AdvanceCreateRequest dto) {
        return AdvanceRequest.builder()
                .employeeId(dto.getEmployeeId())
                .amount(dto.getAmount())
                .requestDate(LocalDate.now())
                .status(AdvanceStatus.PENDING)
                .build();
    }

    public static AdvanceResponse toResponse(AdvanceRequest entity) {
        return AdvanceResponse.builder()
                .id(entity.getId())
                .employeeId(entity.getEmployeeId())
                .amount(entity.getAmount())
                .requestDate(entity.getRequestDate())
                .status(entity.getStatus())
                .adminComment(entity.getAdminComment())
                .build();
    }
}
