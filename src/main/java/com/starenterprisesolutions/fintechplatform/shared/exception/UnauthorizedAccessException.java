package com.starenterprisesolutions.fintechplatform.shared.exception;

public class UnauthorizedAccessException extends BusinessException {
    
    public UnauthorizedAccessException(String message) {
        super(message);
    }
    
    public UnauthorizedAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}