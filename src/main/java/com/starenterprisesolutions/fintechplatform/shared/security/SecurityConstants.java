package com.starenterprisesolutions.fintechplatform.shared.security;

public final class SecurityConstants {
    
    public static final String ROLE_USER = "USER";
    public static final String ROLE_ADMIN = "ADMIN";
    
    public static final String BEARER_PREFIX = "Bearer ";
    public static final String AUTHORIZATION_HEADER = "Authorization";
    
    public static final String API_KEY_HEADER = "X-API-Key";
    public static final String SIGNATURE_HEADER = "X-Signature";
    
    private SecurityConstants() {
        throw new UnsupportedOperationException("Constants class");
    }
}