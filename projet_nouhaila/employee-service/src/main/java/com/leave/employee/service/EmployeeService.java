package com.leave.employee.service;

import com.leave.employee.dto.EmployeeRequest;
import com.leave.employee.dto.EmployeeResponse;

import java.util.List;

/**
 * Service interface for employee operations.
 */
public interface EmployeeService {

    List<EmployeeResponse> getAllEmployees();

    EmployeeResponse getEmployeeById(Long id);

    EmployeeResponse getEmployeeByEmail(String email);

    EmployeeResponse createEmployee(EmployeeRequest request);

    EmployeeResponse updateEmployee(Long id, EmployeeRequest request);

    void deleteEmployee(Long id);
}
