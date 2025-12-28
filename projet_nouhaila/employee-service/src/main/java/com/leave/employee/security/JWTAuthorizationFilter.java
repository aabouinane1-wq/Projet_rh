package com.leave.employee.security;

import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTVerificationException;
import com.auth0.jwt.interfaces.DecodedJWT;
import com.auth0.jwt.interfaces.JWTVerifier;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Filter that validates JWT tokens on protected endpoints.
 * Extracts user information and sets the SecurityContext.
 */
public class JWTAuthorizationFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain) throws ServletException, IOException {

        String authorizationHeader = request.getHeader(SecurityParameters.HEADER);

        // If no token or wrong format, continue without authentication
        if (authorizationHeader == null || !authorizationHeader.startsWith(SecurityParameters.PREFIX)) {
            filterChain.doFilter(request, response);
            return;
        }

        try {
            // Extract token (remove "Bearer " prefix)
            String jwt = authorizationHeader.substring(SecurityParameters.PREFIX.length());

            // Verify and decode the token
            JWTVerifier verifier = JWT.require(Algorithm.HMAC256(SecurityParameters.SECRET)).build();
            DecodedJWT decodedJWT = verifier.verify(jwt);

            // Extract claims
            String username = decodedJWT.getSubject();
            List<String> roles = decodedJWT.getClaim("roles").asList(String.class);
            Long employeeId = decodedJWT.getClaim("employeeId").asLong();

            // Build authorities from roles
            Collection<GrantedAuthority> authorities = new ArrayList<>();
            if (roles != null) {
                for (String role : roles) {
                    authorities.add(new SimpleGrantedAuthority(role));
                }
            }

            // Create authentication token with employee ID as details
            UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                    username, null, authorities);
            authToken.setDetails(employeeId);

            // Set the authentication in the security context
            SecurityContextHolder.getContext().setAuthentication(authToken);

            // Add employee ID to request header for downstream use
            // This allows services to know which employee is making the request
            if (employeeId != null) {
                // Can't modify headers directly, but we can use attributes
                request.setAttribute("employeeId", employeeId);
            }

        } catch (JWTVerificationException e) {
            // Invalid token - clear context and let the request continue
            // The security config will handle the 401/403 response
            SecurityContextHolder.clearContext();
        }

        filterChain.doFilter(request, response);
    }
}
