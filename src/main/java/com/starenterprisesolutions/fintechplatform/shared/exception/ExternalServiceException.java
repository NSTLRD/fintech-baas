package com.starenterprisesolutions.fintechplatform.shared.exception;

public class ExternalServiceException extends BusinessException {
    
    public ExternalServiceException(String message) {
        super(message);
    }
    
    public ExternalServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}