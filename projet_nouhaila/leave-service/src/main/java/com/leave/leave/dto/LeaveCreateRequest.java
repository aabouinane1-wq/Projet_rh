package com.leave.leave.dto;

import com.leave.leave.model.LeaveType;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Request DTO for creating a leave request.
 * Used by employees to submit a new leave request.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LeaveCreateRequest {

    @NotNull(message = "L'ID de l'employé est obligatoire")
    private Long employeeId;

    @NotNull(message = "La date de début est obligatoire")
    @Future(message = "La date de début doit être dans le futur")
    private LocalDate startDate;

    @NotNull(message = "La date de fin est obligatoire")
    @Future(message = "La date de fin doit être dans le futur")
    private LocalDate endDate;

    @NotNull(message = "Le type de congé est obligatoire")
    private LeaveType type;

    private String reason;
}
