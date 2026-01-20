package com.nmimo.safedb.service;

import com.initech.safedb.SimpleSafeDB;
import com.initech.safedb.sdk.exception.SafeDBSDKException;
import com.nmimo.safedb.exception.SafeDbDecryptionException;
import com.nmimo.safedb.exception.SafeDbEncryptionException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class SafeDbService {

    private static final SimpleSafeDB safedb = SimpleSafeDB.getInstance();
    private static final String userName = "SAFEDB";
    private static final String tableName = "SAFEDB.POLICY";

    /**
     * 데이터 암호화
     * @param columnName 암호화 정책 컬럼명
     * @param data 암호화할 데이터
     * @return 암호화된 데이터
     * @throws SafeDbEncryptionException 암호화 실패 시
     */
    public String encrypt(String columnName, String data) {
        if (data == null) {
            throw new SafeDbEncryptionException("암호화할 데이터가 null입니다.");
        }

        try {
            // SafeDB 로그인 확인
            if (!safedb.login()) {
                boolean isLoggedIn = safedb.getSafeDBConfigMgr().isLoginCheck();
                if (!isLoggedIn) {
                    throw new SafeDbEncryptionException("SafeDB 로그인에 실패했습니다.");
                }
            }

            byte[] byteData = data.getBytes();
            byte[] encryptedBytes = safedb.encrypt(userName, tableName, columnName, byteData);
            
            if (encryptedBytes == null || encryptedBytes.length == 0) {
                throw new SafeDbEncryptionException("암호화 결과가 비어있습니다. columnName: " + columnName);
            }

            return new String(encryptedBytes);
        } catch (SafeDBSDKException e) {
            log.error("SafeDB 암호화 실패 - columnName: {}, error: {}", columnName, e.getMessage(), e);
            throw new SafeDbEncryptionException("데이터 암호화 중 오류가 발생했습니다. columnName: " + columnName, e);
        } catch (Exception e) {
            log.error("예상치 못한 암호화 오류 - columnName: {}, error: {}", columnName, e.getMessage(), e);
            throw new SafeDbEncryptionException("예상치 못한 오류가 발생했습니다. columnName: " + columnName, e);
        }
    }

    /**
     * 데이터 복호화
     * @param columnName 복호화 정책 컬럼명
     * @param data 복호화할 데이터
     * @return 복호화된 데이터
     * @throws SafeDbDecryptionException 복호화 실패 시
     */
    public String decrypt(String columnName, String data) {
        if (data == null) {
            throw new SafeDbDecryptionException("복호화할 데이터가 null입니다.");
        }

        try {
            // SafeDB 로그인 확인
            if (!safedb.login()) {
                boolean isLoggedIn = safedb.getSafeDBConfigMgr().isLoginCheck();
                if (!isLoggedIn) {
                    throw new SafeDbDecryptionException("SafeDB 로그인에 실패했습니다.");
                }
            }

            byte[] byteData = data.getBytes();
            byte[] decryptedBytes = safedb.decrypt(userName, tableName, columnName, byteData);
            
            if (decryptedBytes == null || decryptedBytes.length == 0) {
                throw new SafeDbDecryptionException("복호화 결과가 비어있습니다. columnName: " + columnName);
            }

            return new String(decryptedBytes);
        } catch (SafeDBSDKException e) {
            log.error("SafeDB 복호화 실패 - columnName: {}, error: {}", columnName, e.getMessage(), e);
            throw new SafeDbDecryptionException("데이터 복호화 중 오류가 발생했습니다. columnName: " + columnName, e);
        } catch (Exception e) {
            log.error("예상치 못한 복호화 오류 - columnName: {}, error: {}", columnName, e.getMessage(), e);
            throw new SafeDbDecryptionException("예상치 못한 오류가 발생했습니다. columnName: " + columnName, e);
        }
    }
}
