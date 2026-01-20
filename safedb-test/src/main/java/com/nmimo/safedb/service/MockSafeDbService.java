package com.nmimo.safedb.service;

import com.nmimo.safedb.exception.SafeDbDecryptionException;
import com.nmimo.safedb.exception.SafeDbEncryptionException;
import org.springframework.stereotype.Service;

/**
 * 실제 SafeDB SDK 없이 테스트하기 위한 Mock 서비스
 */
@Service
public class MockSafeDbService implements SafeDbService {

    /**
     * 데이터 암호화 (Mock)
     */
    public String encrypt(String columnName, String data) {
        if (data == null) {
            throw new SafeDbEncryptionException("암호화할 데이터가 null입니다.");
        }

        // 간단한 Mock 암호화: "[ENCRYPTED:columnName:data]" 형식
        String encrypted = "[ENCRYPTED:" + columnName + ":" + data + "]";
        System.out.println("Mock 암호화 - columnName: " + columnName + ", original: " + data + ", encrypted: " + encrypted);
        return encrypted;
    }

    /**
     * 데이터 복호화 (Mock)
     */
    public String decrypt(String columnName, String data) {
        if (data == null) {
            throw new SafeDbDecryptionException("복호화할 데이터가 null입니다.");
        }

        // Mock 암호화 형식에서 원본 추출
        if (data.startsWith("[ENCRYPTED:") && data.endsWith("]")) {
            String prefix = "[ENCRYPTED:" + columnName + ":";
            if (data.startsWith(prefix)) {
                String decrypted = data.substring(prefix.length(), data.length() - 1);
                System.out.println("Mock 복호화 - columnName: " + columnName + ", encrypted: " + data + ", decrypted: " + decrypted);
                return decrypted;
            }
        }

        throw new SafeDbDecryptionException("복호화할 수 없는 형식입니다. columnName: " + columnName);
    }
}
