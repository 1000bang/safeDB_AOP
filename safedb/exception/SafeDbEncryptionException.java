package com.nmimo.safedb.exception;

/**
 * SafeDb 암호화 예외 클래스
 */
public class SafeDbEncryptionException extends SafeDbException {
    
    public SafeDbEncryptionException(String message) {
        super(message);
    }
    
    public SafeDbEncryptionException(String message, Throwable cause) {
        super(message, cause);
    }
}
