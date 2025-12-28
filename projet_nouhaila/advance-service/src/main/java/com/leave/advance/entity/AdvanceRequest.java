package com.leave.advance.entity;

import com.leave.advance.model.AdvanceStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Entity representing a salary advance request.
 */
@Entity
@Table(name = "advance_requests")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdvanceRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long employeeId;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Column(nullable = false)
    private LocalDate requestDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private AdvanceStatus status = AdvanceStatus.PENDING;

    @Column(length = 500)
    private String adminComment;
}
