package com.leave.attendance.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Security configuration for Attendance Service.
 * Only validates tokens - authentication is done by employee-service.
 * Note: CORS is handled by the API Gateway to avoid duplicate headers.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // Disable CSRF (not needed for stateless JWT)
                .csrf(csrf -> csrf.disable())

                // Disable CORS - handled by API Gateway
                .cors(cors -> cors.disable())

                // Set session management to stateless
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Set authorization rules
                .authorizeHttpRequests(auth -> auth
                        // Actuator endpoints
                        .requestMatchers("/actuator/**").permitAll()

                        // RH can view all attendance records
                        .requestMatchers(HttpMethod.GET, "/attendance").hasAuthority("RH")
                        .requestMatchers(HttpMethod.GET, "/attendance/summary/**").hasAuthority("RH")

                        // Employees can view their own attendance
                        .requestMatchers(HttpMethod.GET, "/attendance/employee/**").authenticated()
                        .requestMatchers(HttpMethod.POST, "/attendance").authenticated()

                        // All other requests require authentication
                        .anyRequest().authenticated())

                // Add JWT authorization filter
                .addFilterBefore(new JWTAuthorizationFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
