package com.leave.advance.controller;

import com.leave.advance.dto.AdvanceCreateRequest;
import com.leave.advance.dto.AdvanceResponse;
import com.leave.advance.dto.AdvanceStatusUpdateRequest;
import com.leave.advance.service.IAdvanceService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST Controller for advance request operations.
 * Supports EMPLOYEE actions (create) and RH actions (view pending, approve/reject).
 */
@RestController
@RequestMapping("/advances")
@RequiredArgsConstructor
@Slf4j
public class AdvanceController {

    private final IAdvanceService advanceService;

    // ================== EMPLOYEE ENDPOINTS ==================

    /**
     * Creates a new advance request.
     * Used by EMPLOYEE role.
     * Status is set to PENDING by default.
     */
    @PostMapping
    public ResponseEntity<AdvanceResponse> createAdvanceRequest(
            @Valid @RequestBody AdvanceCreateRequest request) {
        log.info("Creating advance request for employee id {}", request.getEmployeeId());
        AdvanceResponse createdRequest = advanceService.createAdvanceRequest(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(createdRequest);
    }

    /**
     * Retrieves advance requests by employee ID.
     * Used by EMPLOYEE to view their own requests.
     */
    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<List<AdvanceResponse>> getAdvanceRequestsByEmployeeId(
            @PathVariable Long employeeId) {
        log.info("Fetching advance requests for employee id {}", employeeId);
        return ResponseEntity.ok(advanceService.getAdvanceRequestsByEmployeeId(employeeId));
    }

    // ================== RH ENDPOINTS ==================

    /**
     * (RH) Retrieves all pending advance requests.
     */
    @GetMapping("/pending")
    public ResponseEntity<List<AdvanceResponse>> getPendingAdvanceRequests() {
        log.info("(RH) Fetching all pending advance requests");
        return ResponseEntity.ok(advanceService.getPendingAdvanceRequests());
    }

    /**
     * (RH) Updates the status of an advance request (approve/reject).
     */
    @PutMapping("/{id}/status")
    public ResponseEntity<AdvanceResponse> updateAdvanceStatus(
            @PathVariable Long id,
            @Valid @RequestBody AdvanceStatusUpdateRequest request) {
        log.info("(RH) Updating advance request {} status to {}", id, request.getStatus());
        return ResponseEntity.ok(advanceService.updateAdvanceStatus(id, request));
    }

    // ================== UTILITY ENDPOINTS ==================

    /**
     * Retrieves an advance request by ID.
     */
    @GetMapping("/{id}")
    public ResponseEntity<AdvanceResponse> getAdvanceRequestById(@PathVariable Long id) {
        log.info("Fetching advance request with id {}", id);
        return ResponseEntity.ok(advanceService.getAdvanceRequestById(id));
    }
}
