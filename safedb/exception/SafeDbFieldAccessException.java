package com.nmimo.safedb.exception;

/**
 * SafeDb 필드 접근 예외 클래스
 */
public class SafeDbFieldAccessException extends SafeDbException {
    
    public SafeDbFieldAccessException(String message) {
        super(message);
    }
    
    public SafeDbFieldAccessException(String message, Throwable cause) {
        super(message, cause);
    }
}
