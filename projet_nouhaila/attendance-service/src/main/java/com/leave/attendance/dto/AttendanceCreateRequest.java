package com.leave.attendance.dto;

import com.leave.attendance.model.AttendanceType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Positive;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

/**
 * Request DTO for creating an attendance record.
 * Used by RH to log incidents.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttendanceCreateRequest {

    @NotNull(message = "L'ID de l'employé est obligatoire")
    private Long employeeId;

    @NotNull(message = "La date est obligatoire")
    @PastOrPresent(message = "La date ne peut pas être dans le futur")
    private LocalDate date;

    @NotNull(message = "Le type d'incident est obligatoire")
    private AttendanceType type;

    /**
     * Duration in minutes for delays.
     * Required when type is RETARD.
     */
    @Positive(message = "La durée doit être positive")
    private Integer durationMinutes;

    private String justification;
}
