package com.leave.employee.controller;

import com.leave.employee.dto.EmployeeResponse;
import com.leave.employee.dto.RegisterRequest;
import com.leave.employee.entity.Employee;
import com.leave.employee.mapper.EmployeeMapper;
import com.leave.employee.model.Role;
import com.leave.employee.repository.EmployeeRepository;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * Controller for authentication endpoints.
 * Login is handled by JWTAuthenticationFilter, this handles registration.
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final EmployeeRepository employeeRepository;
    private final PasswordEncoder passwordEncoder;
    private final EmployeeMapper employeeMapper;

    /**
     * Register a new employee.
     */
    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        // Check if email already exists
        if (employeeRepository.findByEmail(request.getEmail()).isPresent()) {
            Map<String, String> error = new HashMap<>();
            error.put("error", "Email already exists");
            error.put("message", "Un compte avec cet email existe déjà");
            return ResponseEntity.status(HttpStatus.CONFLICT).body(error);
        }

        // Create new employee with encoded password
        Employee employee = Employee.builder()
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole() != null ? request.getRole() : Role.EMPLOYEE)
                .build();

        Employee savedEmployee = employeeRepository.save(employee);

        EmployeeResponse response = employeeMapper.toResponse(savedEmployee);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    /**
     * Health check endpoint.
     */
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        Map<String, String> response = new HashMap<>();
        response.put("status", "UP");
        response.put("service", "employee-service-auth");
        return ResponseEntity.ok(response);
    }
}
