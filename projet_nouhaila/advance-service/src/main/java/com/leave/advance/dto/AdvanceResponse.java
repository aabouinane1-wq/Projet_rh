package com.leave.advance.dto;

import com.leave.advance.model.AdvanceStatus;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Response DTO for advance request data.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdvanceResponse {

    private Long id;
    private Long employeeId;
    private BigDecimal amount;
    private LocalDate requestDate;
    private AdvanceStatus status;
    private String adminComment;
}
