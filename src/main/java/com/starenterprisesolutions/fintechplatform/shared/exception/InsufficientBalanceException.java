package com.starenterprisesolutions.fintechplatform.shared.exception;

public class InsufficientBalanceException extends BusinessException {
    
    public InsufficientBalanceException(String message) {
        super(message);
    }
    
    public InsufficientBalanceException(String message, Throwable cause) {
        super(message, cause);
    }
}