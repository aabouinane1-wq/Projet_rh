package com.leave.leave.service.impl;

import com.leave.leave.dto.AIRecommendationDTO;
import com.leave.leave.dto.EmployeeDTO;
import com.leave.leave.dto.LeaveCreateRequest;
import com.leave.leave.dto.LeaveResponse;
import com.leave.leave.entity.LeaveRequest;
import com.leave.leave.exception.ResourceNotFoundException;
import com.leave.leave.mapper.LeaveMapper;
import com.leave.leave.model.LeaveStatus;
import com.leave.leave.repository.LeaveRequestRepository;
import com.leave.leave.service.LeaveService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of ILeaveService.
 * Uses WebClient with @LoadBalanced to communicate with employee-service and
 * ai-support-service.
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class LeaveServiceImpl implements LeaveService {

    private final LeaveRequestRepository leaveRequestRepository;
    private final WebClient.Builder webClientBuilder;

    /**
     * Retrieves an employee by ID from employee-service using WebClient.
     * Uses @LoadBalanced WebClient.Builder to resolve the Eureka service name.
     *
     * @param employeeId the ID of the employee to retrieve
     * @return EmployeeDTO if found
     * @throws ResourceNotFoundException if employee not found
     */
    @Override
    @Transactional(readOnly = true)
    public EmployeeDTO getEmployeeById(Long employeeId) {
        log.info("Fetching employee with id {} from employee-service", employeeId);
        try {
            EmployeeDTO employee = webClientBuilder.build()
                    .get()
                    .uri("http://employee-service/employees/{id}", employeeId)
                    .retrieve()
                    .bodyToMono(EmployeeDTO.class)
                    .block();

            if (employee == null) {
                log.warn("Employee with id {} not found", employeeId);
                throw new ResourceNotFoundException("Employee", "id", employeeId);
            }
            log.debug("Successfully retrieved employee: {}", employee.getFullName());
            return employee;
        } catch (WebClientResponseException.NotFound e) {
            log.warn("Employee with id {} not found in employee-service", employeeId);
            throw new ResourceNotFoundException("Employee", "id", employeeId);
        }
    }

    /**
     * Safely fetches employee info, returns null if not found (for list
     * enrichment).
     */
    private EmployeeDTO getEmployeeSafely(Long employeeId) {
        try {
            return getEmployeeById(employeeId);
        } catch (ResourceNotFoundException e) {
            log.warn("Could not enrich with employee name for id {}", employeeId);
            return null;
        }
    }

    /**
     * Fetches AI recommendation for an employee from ai-support-service.
     * Returns null if service is unavailable.
     */
    private AIRecommendationDTO getAIRecommendationSafely(Long employeeId) {
        log.info("Fetching AI recommendation for employee id {} from ai-support-service", employeeId);
        try {
            AIRecommendationDTO recommendation = webClientBuilder.build()
                    .get()
                    .uri("http://ai-support-service/ai/recommendation/{employeeId}", employeeId)
                    .retrieve()
                    .bodyToMono(AIRecommendationDTO.class)
                    .block();

            if (recommendation != null) {
                log.debug("AI recommendation for employee {}: priority={}", employeeId, recommendation.getPriority());
            }
            return recommendation;
        } catch (WebClientResponseException e) {
            log.warn("Error fetching AI recommendation for employee id {}: {}", employeeId, e.getMessage());
            return null;
        } catch (Exception e) {
            log.warn("Could not fetch AI recommendation for employee id {}: {}", employeeId, e.getMessage());
            return null;
        }
    }

    @Override
    public LeaveResponse createLeaveRequest(LeaveCreateRequest request) {
        log.info("Creating leave request for employee id {}", request.getEmployeeId());

        // Validate employee exists by calling employee-service
        EmployeeDTO employee = getEmployeeById(request.getEmployeeId());

        LeaveRequest leaveRequest = LeaveMapper.toEntity(request);
        LeaveRequest savedRequest = leaveRequestRepository.save(leaveRequest);

        log.info("Leave request created with id {}", savedRequest.getId());
        return LeaveMapper.toResponse(savedRequest, employee);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LeaveResponse> getAllLeaveRequests() {
        log.info("Fetching all leave requests");
        return leaveRequestRepository.findAll()
                .stream()
                .map(leave -> {
                    EmployeeDTO employee = getEmployeeSafely(leave.getEmployeeId());
                    return LeaveMapper.toResponse(leave, employee);
                })
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public LeaveResponse getLeaveRequestById(Long id) {
        log.info("Fetching leave request with id {}", id);
        LeaveRequest leave = leaveRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("LeaveRequest", "id", id));

        EmployeeDTO employee = getEmployeeSafely(leave.getEmployeeId());
        return LeaveMapper.toResponse(leave, employee);
    }

    @Override
    @Transactional(readOnly = true)
    public List<LeaveResponse> getLeaveRequestsByEmployeeId(Long employeeId) {
        log.info("Fetching leave requests for employee id {}", employeeId);
        return leaveRequestRepository.findByEmployeeId(employeeId)
                .stream()
                .map(LeaveMapper::toResponse)
                .collect(Collectors.toList());
    }

    /**
     * (RH) Retrieves all pending leave requests.
     * IMPORTANT: Each response is enriched with:
     * 1. Employee name via WebClient call to employee-service
     * 2. AI priority via WebClient call to ai-support-service
     * This allows RH to see WHO made the request and the AI recommendation.
     */
    @Override
    @Transactional(readOnly = true)
    public List<LeaveResponse> getPendingLeaveRequests() {
        log.info("(RH) Fetching all pending leave requests with AI priority enrichment");

        List<LeaveRequest> pendingRequests = leaveRequestRepository.findByStatus(LeaveStatus.PENDING);
        log.info("Found {} pending requests", pendingRequests.size());

        return pendingRequests.stream()
                .map(leave -> {
                    // Enrich each leave request with employee name from employee-service
                    EmployeeDTO employee = getEmployeeSafely(leave.getEmployeeId());

                    // Enrich with AI priority from ai-support-service
                    AIRecommendationDTO aiRecommendation = getAIRecommendationSafely(leave.getEmployeeId());
                    String priority = aiRecommendation != null ? aiRecommendation.getPriority() : null;

                    LeaveResponse response = LeaveMapper.toResponse(leave, employee, priority);
                    log.debug("Enriched leave request {} with employee name: {}, priority: {}",
                            leave.getId(), response.getEmployeeName(), response.getPriority());
                    return response;
                })
                .collect(Collectors.toList());
    }

    /**
     * (RH) Approves a leave request.
     * Sets the status to APPROVED.
     */
    @Override
    public LeaveResponse approveLeaveRequest(Long id) {
        log.info("(RH) Approving leave request with id {}", id);

        LeaveRequest leaveRequest = leaveRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("LeaveRequest", "id", id));

        leaveRequest.setStatus(LeaveStatus.APPROVED);
        LeaveRequest updatedRequest = leaveRequestRepository.save(leaveRequest);

        log.info("Leave request {} approved successfully", id);
        EmployeeDTO employee = getEmployeeSafely(updatedRequest.getEmployeeId());
        return LeaveMapper.toResponse(updatedRequest, employee);
    }

    /**
     * (RH) Rejects a leave request.
     * Sets the status to REJECTED.
     */
    @Override
    public LeaveResponse rejectLeaveRequest(Long id) {
        log.info("(RH) Rejecting leave request with id {}", id);

        LeaveRequest leaveRequest = leaveRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("LeaveRequest", "id", id));

        leaveRequest.setStatus(LeaveStatus.REJECTED);
        LeaveRequest updatedRequest = leaveRequestRepository.save(leaveRequest);

        log.info("Leave request {} rejected", id);
        EmployeeDTO employee = getEmployeeSafely(updatedRequest.getEmployeeId());
        return LeaveMapper.toResponse(updatedRequest, employee);
    }

    @Override
    public void deleteLeaveRequest(Long id) {
        log.info("Deleting leave request with id {}", id);
        LeaveRequest leaveRequest = leaveRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("LeaveRequest", "id", id));
        leaveRequestRepository.delete(leaveRequest);
        log.info("Leave request {} deleted", id);
    }

    /**
     * (EMPLOYEE) Cancels a leave request.
     * Only allowed if the status is PENDING.
     * 
     * @throws IllegalStateException if the request is not in PENDING status
     */
    @Override
    public LeaveResponse cancelLeaveRequest(Long id) {
        log.info("(EMPLOYEE) Cancelling leave request with id {}", id);

        LeaveRequest leaveRequest = leaveRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("LeaveRequest", "id", id));

        // Business rule: only PENDING requests can be cancelled
        if (leaveRequest.getStatus() != LeaveStatus.PENDING) {
            log.warn("Cannot cancel leave request {} - status is {}", id, leaveRequest.getStatus());
            throw new IllegalStateException(
                    "Impossible d'annuler une demande déjà traitée. Statut actuel: " + leaveRequest.getStatus());
        }

        leaveRequest.setStatus(LeaveStatus.CANCELLED);
        LeaveRequest updatedRequest = leaveRequestRepository.save(leaveRequest);

        log.info("Leave request {} cancelled successfully", id);
        EmployeeDTO employee = getEmployeeSafely(updatedRequest.getEmployeeId());
        return LeaveMapper.toResponse(updatedRequest, employee);
    }
}
