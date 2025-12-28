package com.leave.attendance.repository;

import com.leave.attendance.entity.AttendanceRecord;
import com.leave.attendance.model.AttendanceType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

/**
 * Repository for AttendanceRecord entity.
 */
@Repository
public interface AttendanceRecordRepository extends JpaRepository<AttendanceRecord, Long> {

    List<AttendanceRecord> findByEmployeeId(Long employeeId);

    /**
     * Counts attendance records by employee, type, and date range.
     */
    @Query("SELECT COUNT(a) FROM AttendanceRecord a WHERE a.employeeId = :employeeId " +
           "AND a.type = :type AND a.date >= :startDate AND a.date <= :endDate")
    int countByEmployeeIdAndTypeAndDateBetween(
            @Param("employeeId") Long employeeId,
            @Param("type") AttendanceType type,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
}
