package com.nmimo.safedb.enums;

public enum SafeDbColumn {
    IDENTITY_NO("IDENTITY_NO", "개인식별번호 대표 암호화정책"),
    JUMIN_NO("JUMIN_NO", "주민번호 암호화정책"),
    DRIVER_NO("DRIVER_NO", "운전면허번호 암호화정책"),
    FOREIGNER_NO("FOREIGNER_NO", "외국인등록번호 암호화정책"),
    PASSPORT_NO("PASSPORT_NO", "여권번호 암호화정책"),
    FINANCE_NO("FINANCE_NO", "금융정보 대표 암호화정책"),
    CARD_NO("CARD_NO", "카드번호 암호화정책"),
    ACCOUNT_NO("ACCOUNT_NO", "계좌번호 암호화정책"),
    LOCATION_NO("LOCATION_NO", "위치정보 암호화정책"),
    BIO_NO("BIO_NO", "바이오정보 암호화정책"),
    ETC_2way("ETC_2way", "기타항목 양방향 암호화정책"),
    ETC_1way("ETC_1way", "기타항목 일방향 암호화정책 "),
    PASSWORD_NO("PASSWORD_NO", "비밀번호 일방향 암호화정책"),
    DEVICE_ID("DEVICE_ID", "주요 개인정보(이름, 생년월일, 성별, 휴대폰번호, 이메일, 상세주소) "),
    PERSONAL_INFO("PERSONAL_INFO", "단말/USIM정보"),
    ;

    private final String columnName;
    private final String description;

    SafeDbColumn(String columnName, String description) {
        this.columnName = columnName;
        this.description = description;
    }

    public String getColumnName() {
        return columnName;
    }

    public String getDescription() {
        return description;
    }
}
