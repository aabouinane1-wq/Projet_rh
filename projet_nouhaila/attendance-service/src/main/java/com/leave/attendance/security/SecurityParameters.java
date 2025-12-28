package com.leave.attendance.security;

/**
 * Security constants for JWT configuration.
 * Must match the values in employee-service.
 */
public class SecurityParameters {

    /**
     * JWT token expiration time: 3 days in milliseconds
     */
    public static final long EXPIRATION_TIME = 3 * 24 * 60 * 60 * 1000L;

    /**
     * Secret key for signing JWT tokens.
     * Must match the secret used in employee-service.
     */
    public static final String SECRET = "RhProject2024SecretKeyForJWTAuthentication!@#";

    /**
     * Prefix for the Authorization header value.
     */
    public static final String PREFIX = "Bearer ";

    /**
     * Header name for the authorization token.
     */
    public static final String HEADER = "Authorization";
}
