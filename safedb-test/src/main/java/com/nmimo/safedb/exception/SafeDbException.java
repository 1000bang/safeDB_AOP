package com.nmimo.safedb.exception;

/**
 * SafeDb 관련 예외 클래스
 */
public class SafeDbException extends RuntimeException {
    
    public SafeDbException(String message) {
        super(message);
    }
    
    public SafeDbException(String message, Throwable cause) {
        super(message, cause);
    }
}
