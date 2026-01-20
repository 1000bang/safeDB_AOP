package com.nmimo.safedb;

import com.nmimo.safedb.example.FinancialAccountDTO;
import com.nmimo.safedb.service.SafeDbFieldProcessor;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("SafeDbFieldProcessor 테스트")
class SafeDbFieldProcessorTest {

    private SafeDbFieldProcessor processor;

    @BeforeEach
    void setUp() {
        processor = new SafeDbFieldProcessor();
    }

    @Test
    @DisplayName("단일 객체 암호화/복호화 테스트")
    void testEncryptDecryptSingleObject() {
        // given
        FinancialAccountDTO account = new FinancialAccountDTO();
        account.setAccountId(1L);
        account.setAccountName("홍길동");
        account.setAccountNumber("1234567890123456");
        account.setCardNumber("1234-5678-9012-3456");
        account.setIdentityNumber("123456-1234567");
        account.setBankName("테스트은행");
        account.setBalance(new BigDecimal("1000000"));

        System.out.println("\n=== 원본 데이터 ===");
        System.out.println("accountNumber: " + account.getAccountNumber());
        System.out.println("cardNumber: " + account.getCardNumber());
        System.out.println("identityNumber: " + account.getIdentityNumber());

        // when - 암호화
        processor.encryptFields(account);

        System.out.println("\n=== 암호화 후 ===");
        System.out.println("accountNumber: " + account.getAccountNumber());
        System.out.println("cardNumber: " + account.getCardNumber());
        System.out.println("identityNumber: " + account.getIdentityNumber());

        // then - 암호화 확인
        assertTrue(account.getAccountNumber().startsWith("[ENCRYPTED:"));
        assertTrue(account.getCardNumber().startsWith("[ENCRYPTED:"));
        assertTrue(account.getIdentityNumber().startsWith("[ENCRYPTED:"));
        assertEquals("테스트은행", account.getBankName()); // 암호화 안 된 필드

        // when - 복호화
        processor.decryptFields(account);

        System.out.println("\n=== 복호화 후 ===");
        System.out.println("accountNumber: " + account.getAccountNumber());
        System.out.println("cardNumber: " + account.getCardNumber());
        System.out.println("identityNumber: " + account.getIdentityNumber());

        // then - 복호화 확인
        assertEquals("1234567890123456", account.getAccountNumber());
        assertEquals("1234-5678-9012-3456", account.getCardNumber());
        assertEquals("123456-1234567", account.getIdentityNumber());
    }

    @Test
    @DisplayName("Collection 암호화/복호화 테스트")
    void testEncryptDecryptCollection() {
        // given
        List<FinancialAccountDTO> accounts = new ArrayList<>();
        for (int i = 1; i <= 3; i++) {
            FinancialAccountDTO account = new FinancialAccountDTO();
            account.setAccountId((long) i);
            account.setAccountNumber("1234567890" + i);
            account.setCardNumber("1234-5678-9012-345" + i);
            account.setIdentityNumber("123456-123456" + i);
            accounts.add(account);
        }

        System.out.println("\n=== Collection 원본 ===");
        accounts.forEach(acc -> System.out.println("Account " + acc.getAccountId() + ": " + acc.getAccountNumber()));

        // when - 암호화
        processor.encryptCollection(accounts);

        System.out.println("\n=== Collection 암호화 후 ===");
        accounts.forEach(acc -> System.out.println("Account " + acc.getAccountId() + ": " + acc.getAccountNumber()));

        // then
        accounts.forEach(acc -> assertTrue(acc.getAccountNumber().startsWith("[ENCRYPTED:")));

        // when - 복호화
        processor.decryptCollection(accounts);

        System.out.println("\n=== Collection 복호화 후 ===");
        accounts.forEach(acc -> System.out.println("Account " + acc.getAccountId() + ": " + acc.getAccountNumber()));

        // then
        assertEquals("12345678901", accounts.get(0).getAccountNumber());
        assertEquals("12345678902", accounts.get(1).getAccountNumber());
        assertEquals("12345678903", accounts.get(2).getAccountNumber());
    }

    @Test
    @DisplayName("Map 암호화/복호화 테스트")
    void testEncryptDecryptMap() {
        // given
        Map<String, FinancialAccountDTO> accountMap = new HashMap<>();
        FinancialAccountDTO account1 = new FinancialAccountDTO();
        account1.setAccountId(1L);
        account1.setAccountNumber("1111111111");
        accountMap.put("key1", account1);

        FinancialAccountDTO account2 = new FinancialAccountDTO();
        account2.setAccountId(2L);
        account2.setAccountNumber("2222222222");
        accountMap.put("key2", account2);

        System.out.println("\n=== Map 원본 ===");
        accountMap.forEach((k, v) -> System.out.println(k + ": " + v.getAccountNumber()));

        // when - 암호화
        accountMap.values().forEach(processor::encryptFields);

        System.out.println("\n=== Map 암호화 후 ===");
        accountMap.forEach((k, v) -> System.out.println(k + ": " + v.getAccountNumber()));

        // then
        assertTrue(accountMap.get("key1").getAccountNumber().startsWith("[ENCRYPTED:"));
        assertTrue(accountMap.get("key2").getAccountNumber().startsWith("[ENCRYPTED:"));

        // when - 복호화
        accountMap.values().forEach(processor::decryptFields);

        System.out.println("\n=== Map 복호화 후 ===");
        accountMap.forEach((k, v) -> System.out.println(k + ": " + v.getAccountNumber()));

        // then
        assertEquals("1111111111", accountMap.get("key1").getAccountNumber());
        assertEquals("2222222222", accountMap.get("key2").getAccountNumber());
    }

    @Test
    @DisplayName("null 값 처리 테스트")
    void testNullHandling() {
        // given
        FinancialAccountDTO account = new FinancialAccountDTO();
        account.setAccountNumber(null);

        // when & then - 예외 없이 처리되어야 함
        assertDoesNotThrow(() -> processor.encryptFields(account));
        assertDoesNotThrow(() -> processor.decryptFields(null));
    }

    @Test
    @DisplayName("SafeDbContainer를 구현하지 않은 객체는 처리하지 않음")
    void testNonSafeDbContainer() {
        // given
        String normalString = "normal";

        // when & then - 예외 없이 처리되어야 함
        assertDoesNotThrow(() -> processor.encryptFields(normalString));
        assertDoesNotThrow(() -> processor.decryptFields(normalString));
    }

    @Test
    @DisplayName("Field 캐싱 성능 테스트")
    void testFieldCaching() {
        // given
        List<FinancialAccountDTO> accounts = new ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            FinancialAccountDTO account = new FinancialAccountDTO();
            account.setAccountId((long) i);
            account.setAccountNumber("1234567890" + i);
            accounts.add(account);
        }

        long startTime = System.currentTimeMillis();

        // when - 1000건 암호화 (캐싱 효과 확인)
        processor.encryptCollection(accounts);

        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;

        System.out.println("\n=== 성능 테스트 ===");
        System.out.println("1000건 암호화 소요 시간: " + duration + "ms");
        System.out.println("1건당 평균: " + (duration / 1000.0) + "ms");

        // then
        assertTrue(duration < 1000, "1000건 처리 시간이 1초 이하여야 함");
        accounts.forEach(acc -> assertTrue(acc.getAccountNumber().startsWith("[ENCRYPTED:")));
    }
}
