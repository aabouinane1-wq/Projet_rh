package com.leave.advance.service.impl;

import com.leave.advance.dto.AdvanceCreateRequest;
import com.leave.advance.dto.AdvanceResponse;
import com.leave.advance.dto.AdvanceStatusUpdateRequest;
import com.leave.advance.entity.AdvanceRequest;
import com.leave.advance.exception.ResourceNotFoundException;
import com.leave.advance.mapper.AdvanceMapper;
import com.leave.advance.model.AdvanceStatus;
import com.leave.advance.repository.AdvanceRequestRepository;
import com.leave.advance.service.IAdvanceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of IAdvanceService.
 */
@Service
@Transactional
@RequiredArgsConstructor
@Slf4j
public class AdvanceServiceImpl implements IAdvanceService {

    private final AdvanceRequestRepository advanceRequestRepository;

    @Override
    public AdvanceResponse createAdvanceRequest(AdvanceCreateRequest request) {
        log.info("Creating advance request for employee id {} with amount {}", 
                request.getEmployeeId(), request.getAmount());

        AdvanceRequest advanceRequest = AdvanceMapper.toEntity(request);
        AdvanceRequest savedRequest = advanceRequestRepository.save(advanceRequest);

        log.info("Advance request created with id {}", savedRequest.getId());
        return AdvanceMapper.toResponse(savedRequest);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdvanceResponse> getPendingAdvanceRequests() {
        log.info("(RH) Fetching all pending advance requests");

        List<AdvanceRequest> pendingRequests = advanceRequestRepository.findByStatus(AdvanceStatus.PENDING);
        log.info("Found {} pending advance requests", pendingRequests.size());

        return pendingRequests.stream()
                .map(AdvanceMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    public AdvanceResponse updateAdvanceStatus(Long id, AdvanceStatusUpdateRequest request) {
        log.info("(RH) Updating advance request {} to status {}", id, request.getStatus());

        AdvanceRequest advanceRequest = advanceRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AdvanceRequest", "id", id));

        advanceRequest.setStatus(request.getStatus());
        advanceRequest.setAdminComment(request.getAdminComment());

        AdvanceRequest updatedRequest = advanceRequestRepository.save(advanceRequest);
        log.info("Advance request {} updated to status {}", id, request.getStatus());

        return AdvanceMapper.toResponse(updatedRequest);
    }

    @Override
    @Transactional(readOnly = true)
    public AdvanceResponse getAdvanceRequestById(Long id) {
        log.info("Fetching advance request with id {}", id);

        AdvanceRequest advanceRequest = advanceRequestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("AdvanceRequest", "id", id));

        return AdvanceMapper.toResponse(advanceRequest);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AdvanceResponse> getAdvanceRequestsByEmployeeId(Long employeeId) {
        log.info("Fetching advance requests for employee id {}", employeeId);

        return advanceRequestRepository.findByEmployeeId(employeeId).stream()
                .map(AdvanceMapper::toResponse)
                .collect(Collectors.toList());
    }
}
