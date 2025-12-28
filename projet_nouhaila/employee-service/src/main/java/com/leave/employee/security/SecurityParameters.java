package com.leave.employee.security;

/**
 * Security constants for JWT configuration.
 * These values should be externalized to config in production.
 */
public class SecurityParameters {

    /**
     * JWT token expiration time: 3 days in milliseconds
     */
    public static final long EXPIRATION_TIME = 3 * 24 * 60 * 60 * 1000L;

    /**
     * Secret key for signing JWT tokens.
     * In production, use environment variables or a secrets manager.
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
