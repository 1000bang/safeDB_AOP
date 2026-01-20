package com.nmimo.safedb;

import com.nmimo.safedb.config.AopConfig;
import com.nmimo.safedb.example.FinancialAccountDTO;
import com.nmimo.safedb.mapper.AccountMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringJUnitConfig(classes = {SafeDbAopTest.TestConfig.class, AopConfig.class})
@DisplayName("SafeDb AOP 테스트")
class SafeDbAopTest {

    @Configuration
    @ComponentScan(basePackages = "com.nmimo.safedb")
    static class TestConfig {
    }

    @Autowired
    private AccountMapper accountMapper;

    @BeforeEach
    void setUp() {
        // 각 테스트 전에 저장소 초기화는 필요시 여기서
    }

    @Test
    @DisplayName("AOP를 통한 단일 객체 암호화/복호화 테스트")
    void testAopEncryptDecryptSingleObject() {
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

        // when - 저장 (AOP가 자동으로 암호화)
        accountMapper.insertAccount(account);

        System.out.println("\n=== 저장 후 (AOP 암호화 처리됨) ===");
        System.out.println("accountNumber: " + account.getAccountNumber());
        System.out.println("cardNumber: " + account.getCardNumber());
        System.out.println("identityNumber: " + account.getIdentityNumber());

        // then - 암호화 확인
        assertTrue(account.getAccountNumber().startsWith("[ENCRYPTED:"));
        assertTrue(account.getCardNumber().startsWith("[ENCRYPTED:"));
        assertTrue(account.getIdentityNumber().startsWith("[ENCRYPTED:"));
        assertEquals("테스트은행", account.getBankName()); // 암호화 안 된 필드

        // when - 조회 (AOP가 자동으로 복호화)
        FinancialAccountDTO found = accountMapper.findAccountById(1L);

        System.out.println("\n=== 조회 후 (AOP 복호화 처리됨) ===");
        System.out.println("accountNumber: " + found.getAccountNumber());
        System.out.println("cardNumber: " + found.getCardNumber());
        System.out.println("identityNumber: " + found.getIdentityNumber());

        // then - 복호화 확인
        assertNotNull(found);
        assertEquals("1234567890123456", found.getAccountNumber());
        assertEquals("1234-5678-9012-3456", found.getCardNumber());
        assertEquals("123456-1234567", found.getIdentityNumber());
    }

    @Test
    @DisplayName("AOP를 통한 Collection 암호화/복호화 테스트")
    void testAopEncryptDecryptCollection() {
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

        // when - 저장 (각각 암호화)
        for (FinancialAccountDTO account : accounts) {
            accountMapper.insertAccount(account);
        }

        System.out.println("\n=== 저장 후 (AOP 암호화 처리됨) ===");
        accounts.forEach(acc -> System.out.println("Account " + acc.getAccountId() + ": " + acc.getAccountNumber()));

        // then
        accounts.forEach(acc -> assertTrue(acc.getAccountNumber().startsWith("[ENCRYPTED:")));

        // when - 조회 (각각 복호화)
        FinancialAccountDTO found1 = accountMapper.findAccountById(1L);
        FinancialAccountDTO found2 = accountMapper.findAccountById(2L);
        FinancialAccountDTO found3 = accountMapper.findAccountById(3L);

        System.out.println("\n=== 조회 후 (AOP 복호화 처리됨) ===");
        System.out.println("Account 1: " + found1.getAccountNumber());
        System.out.println("Account 2: " + found2.getAccountNumber());
        System.out.println("Account 3: " + found3.getAccountNumber());

        // then
        assertEquals("12345678901", found1.getAccountNumber());
        assertEquals("12345678902", found2.getAccountNumber());
        assertEquals("12345678903", found3.getAccountNumber());
    }

    @Test
    @DisplayName("AOP를 통한 Map 처리 테스트")
    void testAopEncryptDecryptMap() {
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

        // when - 저장
        accountMap.values().forEach(accountMapper::insertAccount);

        System.out.println("\n=== 저장 후 (AOP 암호화 처리됨) ===");
        accountMap.forEach((k, v) -> System.out.println(k + ": " + v.getAccountNumber()));

        // then
        assertTrue(accountMap.get("key1").getAccountNumber().startsWith("[ENCRYPTED:"));
        assertTrue(accountMap.get("key2").getAccountNumber().startsWith("[ENCRYPTED:"));

        // when - 조회
        FinancialAccountDTO found1 = accountMapper.findAccountById(1L);
        FinancialAccountDTO found2 = accountMapper.findAccountById(2L);

        System.out.println("\n=== 조회 후 (AOP 복호화 처리됨) ===");
        System.out.println("key1: " + found1.getAccountNumber());
        System.out.println("key2: " + found2.getAccountNumber());

        // then
        assertEquals("1111111111", found1.getAccountNumber());
        assertEquals("2222222222", found2.getAccountNumber());
    }

    @Test
    @DisplayName("AOP Field 캐싱 성능 테스트")
    void testAopFieldCachingPerformance() {
        // given
        List<FinancialAccountDTO> accounts = new ArrayList<>();
        for (int i = 0; i < 1000; i++) {
            FinancialAccountDTO account = new FinancialAccountDTO();
            account.setAccountId((long) i);
            account.setAccountNumber("1234567890" + i);
            accounts.add(account);
        }

        long startTime = System.currentTimeMillis();

        // when - 1000건 저장 (AOP가 자동으로 암호화, Field 캐싱 효과)
        for (FinancialAccountDTO account : accounts) {
            accountMapper.insertAccount(account);
        }

        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;

        System.out.println("\n=== AOP 성능 테스트 ===");
        System.out.println("1000건 저장 소요 시간: " + duration + "ms");
        System.out.println("1건당 평균: " + (duration / 1000.0) + "ms");

        // then
        assertTrue(duration < 2000, "1000건 처리 시간이 2초 이하여야 함");
        accounts.forEach(acc -> assertTrue(acc.getAccountNumber().startsWith("[ENCRYPTED:")));
    }
}
