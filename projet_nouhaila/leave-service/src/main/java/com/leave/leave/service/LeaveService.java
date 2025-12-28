package com.leave.leave.service;

import com.leave.leave.dto.EmployeeDTO;
import com.leave.leave.dto.LeaveCreateRequest;
import com.leave.leave.dto.LeaveResponse;

import java.util.List;

/**
 * Service interface for leave request operations.
 */
public interface LeaveService {

    /**
     * Creates a new leave request.
     * Validates that the employee exists before creating.
     */
    LeaveResponse createLeaveRequest(LeaveCreateRequest request);

    /**
     * Retrieves all leave requests.
     */
    List<LeaveResponse> getAllLeaveRequests();

    /**
     * Retrieves a leave request by ID.
     */
    LeaveResponse getLeaveRequestById(Long id);

    /**
     * Retrieves leave requests by employee ID.
     */
    List<LeaveResponse> getLeaveRequestsByEmployeeId(Long employeeId);

    /**
     * (RH) Retrieves all pending leave requests.
     * Each response is enriched with the employee name via WebClient.
     */
    List<LeaveResponse> getPendingLeaveRequests();

    /**
     * (RH) Approves a leave request.
     */
    LeaveResponse approveLeaveRequest(Long id);

    /**
     * (RH) Rejects a leave request.
     */
    LeaveResponse rejectLeaveRequest(Long id);

    /**
     * Deletes a leave request.
     */
    void deleteLeaveRequest(Long id);

    /**
     * Fetches employee info from employee-service via WebClient.
     */
    EmployeeDTO getEmployeeById(Long employeeId);

    /**
     * (EMPLOYEE) Cancels a leave request.
     * Only allowed if the status is PENDING.
     * 
     * @throws IllegalStateException if the request is not in PENDING status
     */
    LeaveResponse cancelLeaveRequest(Long id);
}
