package com.leave.advance.dto;

import com.leave.advance.model.AdvanceStatus;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Request DTO for updating the status of an advance request.
 * Used by RH to approve or reject requests.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdvanceStatusUpdateRequest {

    @NotNull(message = "Le statut est obligatoire")
    private AdvanceStatus status;

    private String adminComment;
}
