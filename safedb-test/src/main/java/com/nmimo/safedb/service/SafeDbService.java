package com.nmimo.safedb.service;

import com.nmimo.safedb.exception.SafeDbDecryptionException;
import com.nmimo.safedb.exception.SafeDbEncryptionException;
import org.springframework.stereotype.Service;

/**
 * SafeDb 서비스 인터페이스
 */
public interface SafeDbService {
    String encrypt(String columnName, String data);
    String decrypt(String columnName, String data);
}
