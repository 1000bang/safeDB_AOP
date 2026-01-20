package com.nmimo.safedb.exception;

/**
 * SafeDb 복호화 예외 클래스
 */
public class SafeDbDecryptionException extends SafeDbException {
    
    public SafeDbDecryptionException(String message) {
        super(message);
    }
    
    public SafeDbDecryptionException(String message, Throwable cause) {
        super(message, cause);
    }
}
