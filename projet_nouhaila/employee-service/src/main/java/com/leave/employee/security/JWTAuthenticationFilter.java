package com.leave.employee.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.leave.employee.dto.LoginRequest;
import com.leave.employee.entity.Employee;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Filter that handles the authentication (login) process.
 * Intercepts POST /auth/login, validates credentials, and generates JWT token.
 */
public class JWTAuthenticationFilter extends UsernamePasswordAuthenticationFilter {

    private final AuthenticationManager authenticationManager;
    private final MyUserDetailsService userDetailsService;
    private final com.fasterxml.jackson.databind.ObjectMapper objectMapper = new com.fasterxml.jackson.databind.ObjectMapper();

    public JWTAuthenticationFilter(AuthenticationManager authenticationManager,
            MyUserDetailsService userDetailsService) {
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
        // Set the login URL
        setFilterProcessesUrl("/auth/login");
    }

    /**
     * Attempts to authenticate the user with provided credentials.
     */
    @Override
    public Authentication attemptAuthentication(HttpServletRequest request,
            HttpServletResponse response) throws AuthenticationException {
        try {
            // Parse login request from JSON body
            LoginRequest loginRequest = objectMapper
                    .readValue(request.getInputStream(), LoginRequest.class);

            return authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            loginRequest.getEmail(),
                            loginRequest.getPassword()));
        } catch (IOException e) {
            throw new RuntimeException("Failed to parse login request", e);
        }
    }

    /**
     * Called when authentication is successful. Generates JWT token.
     */
    @Override
    protected void successfulAuthentication(HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain,
            Authentication authResult) throws IOException, ServletException {
        User user = (User) authResult.getPrincipal();

        // Get employee details for additional claims
        Employee employee = userDetailsService.loadEmployeeByEmail(user.getUsername());

        // Extract roles
        List<String> roles = new ArrayList<>();
        user.getAuthorities().forEach(authority -> roles.add(authority.getAuthority()));

        // Build the JWT token
        String jwt = JWT.create()
                .withSubject(user.getUsername())
                .withArrayClaim("roles", roles.toArray(new String[0]))
                .withClaim("employeeId", employee.getId())
                .withClaim("firstName", employee.getFirstName())
                .withClaim("lastName", employee.getLastName())
                .withExpiresAt(new Date(System.currentTimeMillis() + SecurityParameters.EXPIRATION_TIME))
                .sign(Algorithm.HMAC256(SecurityParameters.SECRET));

        // Add token to response header
        response.addHeader(SecurityParameters.HEADER, SecurityParameters.PREFIX + jwt);

        // Also return token and user info in response body for easier frontend
        // consumption
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        Map<String, Object> responseBody = new HashMap<>();
        responseBody.put("token", jwt);
        responseBody.put("email", employee.getEmail());
        responseBody.put("employeeId", employee.getId());
        responseBody.put("firstName", employee.getFirstName());
        responseBody.put("lastName", employee.getLastName());
        responseBody.put("role", employee.getRole().name());

        objectMapper.writeValue(response.getOutputStream(), responseBody);
    }

    /**
     * Called when authentication fails.
     */
    @Override
    protected void unsuccessfulAuthentication(HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException failed) throws IOException, ServletException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        Map<String, Object> errorResponse = new HashMap<>();
        errorResponse.put("error", "Authentication failed");
        errorResponse.put("message", "Invalid email or password");

        objectMapper.writeValue(response.getOutputStream(), errorResponse);
    }
}
