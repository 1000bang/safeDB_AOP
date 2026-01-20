package com.nmimo.safedb.mapper;

import com.nmimo.safedb.example.FinancialAccountDTO;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 테스트용 Mapper 구현체
 * AOP가 이 메서드 호출을 가로채서 암호화/복호화 처리
 */
@Component
public class AccountMapper {

    // 메모리 저장소 (테스트용)
    private final Map<Long, FinancialAccountDTO> accountStore = new ConcurrentHashMap<>();

    /**
     * 계좌 저장
     * AOP가 이 메서드 호출 전에 암호화 처리
     */
    public void insertAccount(FinancialAccountDTO account) {
        // 메모리에 저장 (AOP가 이미 암호화 처리함)
        accountStore.put(account.getAccountId(), account);
    }

    /**
     * 계좌 조회
     * AOP가 이 메서드 호출 후에 복호화 처리
     */
    public FinancialAccountDTO findAccountById(Long accountId) {
        // 메모리에서 조회 (AOP가 복호화 처리함)
        FinancialAccountDTO account = accountStore.get(accountId);
        if (account != null) {
            // 복사본 반환 (원본 보호)
            FinancialAccountDTO copy = new FinancialAccountDTO();
            copy.setAccountId(account.getAccountId());
            copy.setAccountName(account.getAccountName());
            copy.setAccountNumber(account.getAccountNumber());
            copy.setCardNumber(account.getCardNumber());
            copy.setIdentityNumber(account.getIdentityNumber());
            copy.setBankName(account.getBankName());
            copy.setBalance(account.getBalance());
            return copy;
        }
        return null;
    }

    /**
     * 모든 계좌 조회
     */
    public List<FinancialAccountDTO> findAllAccounts() {
        List<FinancialAccountDTO> result = new ArrayList<>();
        for (FinancialAccountDTO account : accountStore.values()) {
            FinancialAccountDTO copy = new FinancialAccountDTO();
            copy.setAccountId(account.getAccountId());
            copy.setAccountName(account.getAccountName());
            copy.setAccountNumber(account.getAccountNumber());
            copy.setCardNumber(account.getCardNumber());
            copy.setIdentityNumber(account.getIdentityNumber());
            copy.setBankName(account.getBankName());
            copy.setBalance(account.getBalance());
            result.add(copy);
        }
        return result;
    }
}
