package com.leave.advance.service;

import com.leave.advance.dto.AdvanceCreateRequest;
import com.leave.advance.dto.AdvanceResponse;
import com.leave.advance.dto.AdvanceStatusUpdateRequest;

import java.util.List;

/**
 * Service interface for advance request operations.
 */
public interface IAdvanceService {

    /**
     * Creates a new advance request (Employee action).
     */
    AdvanceResponse createAdvanceRequest(AdvanceCreateRequest request);

    /**
     * Retrieves all pending advance requests (RH action).
     */
    List<AdvanceResponse> getPendingAdvanceRequests();

    /**
     * Updates the status of an advance request (RH action).
     */
    AdvanceResponse updateAdvanceStatus(Long id, AdvanceStatusUpdateRequest request);

    /**
     * Retrieves an advance request by ID.
     */
    AdvanceResponse getAdvanceRequestById(Long id);

    /**
     * Retrieves all advance requests for an employee.
     */
    List<AdvanceResponse> getAdvanceRequestsByEmployeeId(Long employeeId);
}
