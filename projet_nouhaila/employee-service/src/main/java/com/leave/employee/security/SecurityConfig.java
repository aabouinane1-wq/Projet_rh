package com.leave.employee.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Security configuration for the Employee Service (Identity Provider).
 * Handles both authentication (login) and authorization (access control).
 * Note: CORS is handled by the API Gateway to avoid duplicate headers.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final MyUserDetailsService userDetailsService;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
            AuthenticationManager authenticationManager) throws Exception {

        // Create the authentication filter
        JWTAuthenticationFilter authenticationFilter = new JWTAuthenticationFilter(authenticationManager,
                userDetailsService);

        http
                // Disable CSRF (not needed for stateless JWT)
                .csrf(csrf -> csrf.disable())

                // Disable CORS in this service - handled by API Gateway
                .cors(cors -> cors.disable())

                // Set session management to stateless
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // Set authorization rules
                .authorizeHttpRequests(auth -> auth
                        // Public endpoints
                        .requestMatchers("/auth/login").permitAll()
                        .requestMatchers("/auth/register").permitAll()
                        .requestMatchers("/actuator/**").permitAll()

                        // Allow internal service-to-service calls (from Eureka services)
                        // These endpoints are accessible without token for inter-service communication
                        .requestMatchers(HttpMethod.GET, "/employees/{id}").permitAll()
                        .requestMatchers(HttpMethod.GET, "/employees/email/**").permitAll()

                        // RH can access all employee list
                        .requestMatchers(HttpMethod.GET, "/employees").hasAuthority("RH")
                        .requestMatchers(HttpMethod.DELETE, "/employees/**").hasAuthority("RH")

                        // PUT requires authentication
                        .requestMatchers(HttpMethod.PUT, "/employees/{id}").authenticated()

                        // All other requests require authentication
                        .anyRequest().authenticated())

                // Add JWT filters
                .addFilter(authenticationFilter)
                .addFilterBefore(new JWTAuthorizationFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
