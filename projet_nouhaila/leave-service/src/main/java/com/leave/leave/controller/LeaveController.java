package com.leave.leave.controller;

import com.leave.leave.dto.EmployeeDTO;
import com.leave.leave.dto.LeaveCreateRequest;
import com.leave.leave.dto.LeaveResponse;
import com.leave.leave.service.LeaveService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for leave request operations.
 * Supports both EMPLOYEE actions (create, view own) and RH actions (view
 * pending, approve, reject).
 */
@RestController
@RequestMapping("/leaves")
@RequiredArgsConstructor
@Slf4j
public class LeaveController {

    private final LeaveService leaveService;

    // ================== EMPLOYEE ENDPOINTS ==================

    /**
     * Creates a new leave request.
     * Used by EMPLOYEE role.
     * Status is set to PENDING by default.
     */
    @PostMapping
    public ResponseEntity<LeaveResponse> createLeaveRequest(@Valid @RequestBody LeaveCreateRequest request) {
        log.info("Creating leave request for employee id {}", request.getEmployeeId());
        LeaveResponse createdRequest = leaveService.createLeaveRequest(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdRequest);
    }

    /**
     * Retrieves all leave requests.
     */
    @GetMapping
    public ResponseEntity<List<LeaveResponse>> getAllLeaveRequests() {
        log.info("Fetching all leave requests");
        return ResponseEntity.ok(leaveService.getAllLeaveRequests());
    }

    /**
     * Retrieves a leave request by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<LeaveResponse> getLeaveRequestById(@PathVariable Long id) {
        log.info("Fetching leave request with id {}", id);
        return ResponseEntity.ok(leaveService.getLeaveRequestById(id));
    }

    /**
     * Retrieves leave requests by employee ID.
     * Used by EMPLOYEE to view their own requests.
     */
    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<LeaveResponse>> getLeaveRequestsByEmployeeId(@PathVariable Long employeeId) {
        log.info("Fetching leave requests for employee id {}", employeeId);
        return ResponseEntity.ok(leaveService.getLeaveRequestsByEmployeeId(employeeId));
    }

    // ================== RH ENDPOINTS ==================

    /**
     * (RH) Retrieves all pending leave requests.
     * Each response is enriched with the employee name via WebClient call.
     * This allows RH to see WHO made the request.
     */
    @GetMapping("/pending")
    public ResponseEntity<List<LeaveResponse>> getPendingLeaveRequests() {
        log.info("(RH) Fetching all pending leave requests");
        return ResponseEntity.ok(leaveService.getPendingLeaveRequests());
    }

    /**
     * (RH) Approves a leave request.
     * Sets the status to APPROVED.
     */
    @PutMapping("/{id}/approve")
    public ResponseEntity<LeaveResponse> approveLeaveRequest(@PathVariable Long id) {
        log.info("(RH) Approving leave request with id {}", id);
        return ResponseEntity.ok(leaveService.approveLeaveRequest(id));
    }

    /**
     * (RH) Rejects a leave request.
     * Sets the status to REJECTED.
     */
    @PutMapping("/{id}/reject")
    public ResponseEntity<LeaveResponse> rejectLeaveRequest(@PathVariable Long id) {
        log.info("(RH) Rejecting leave request with id {}", id);
        return ResponseEntity.ok(leaveService.rejectLeaveRequest(id));
    }

    // ================== UTILITY ENDPOINTS ==================

    /**
     * Fetches employee info from employee-service via WebClient.
     * Useful for debugging WebClient connectivity.
     */
    @GetMapping("/employee-info/{employeeId}")
    public ResponseEntity<EmployeeDTO> getEmployeeInfo(@PathVariable Long employeeId) {
        log.info("Fetching employee info for id {}", employeeId);
        return ResponseEntity.ok(leaveService.getEmployeeById(employeeId));
    }

    /**
     * Deletes a leave request.
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteLeaveRequest(@PathVariable Long id) {
        log.info("Deleting leave request with id {}", id);
        leaveService.deleteLeaveRequest(id);
        return ResponseEntity.noContent().build();
    }

    /**
     * (EMPLOYEE) Cancels a leave request.
     * Only allowed if the status is PENDING.
     */
    @PutMapping("/{id}/cancel")
    public ResponseEntity<LeaveResponse> cancelLeaveRequest(@PathVariable Long id) {
        log.info("(EMPLOYEE) Cancelling leave request with id {}", id);
        return ResponseEntity.ok(leaveService.cancelLeaveRequest(id));
    }
}
