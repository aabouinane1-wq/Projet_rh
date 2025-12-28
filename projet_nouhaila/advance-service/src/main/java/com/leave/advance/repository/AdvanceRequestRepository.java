package com.leave.advance.repository;

import com.leave.advance.entity.AdvanceRequest;
import com.leave.advance.model.AdvanceStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository for AdvanceRequest entity.
 */
@Repository
public interface AdvanceRequestRepository extends JpaRepository<AdvanceRequest, Long> {

    List<AdvanceRequest> findByStatus(AdvanceStatus status);

    List<AdvanceRequest> findByEmployeeId(Long employeeId);
}
