package com.nmimo.safedb.example;

import com.nmimo.safedb.SafeDbContainer;
import com.nmimo.safedb.annotation.SafeDbHandler;
import com.nmimo.safedb.enums.SafeDbColumn;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 금융 계좌 정보 DTO
 * SafeDbContainer 인터페이스를 구현하여 자동 암호화/복호화 처리
 */
public class FinancialAccountDTO implements SafeDbContainer {
    private Long accountId;
    private String accountName;
    
    // 금융 정보 암호화
    @SafeDbHandler(column = SafeDbColumn.ACCOUNT_NO)
    private String accountNumber;
    
    @SafeDbHandler(column = SafeDbColumn.CARD_NO)
    private String cardNumber;
    
    // 개인식별번호 암호화
    @SafeDbHandler(column = SafeDbColumn.IDENTITY_NO)
    private String identityNumber;
    
    // 일반 정보 (암호화 안 함)
    private String bankName;
    private BigDecimal balance;

    public Long getAccountId() {
        return accountId;
    }

    public void setAccountId(Long accountId) {
        this.accountId = accountId;
    }

    public String getAccountName() {
        return accountName;
    }

    public void setAccountName(String accountName) {
        this.accountName = accountName;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    public String getCardNumber() {
        return cardNumber;
    }

    public void setCardNumber(String cardNumber) {
        this.cardNumber = cardNumber;
    }

    public String getIdentityNumber() {
        return identityNumber;
    }

    public void setIdentityNumber(String identityNumber) {
        this.identityNumber = identityNumber;
    }

    public String getBankName() {
        return bankName;
    }

    public void setBankName(String bankName) {
        this.bankName = bankName;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
}
