package com.nmimo.safedb.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum SafeDbColumn {
    KT_IDENTITY_NO("KT_IDENTITY_NO", "개인식별번호 대표 암호화정책"),
    KT_JUMIN_NO("KT_JUMIN_NO", "주민번호 암호화정책"),
    KT_DRIVER_NO("KT_DRIVER_NO", "운전면허번호 암호화정책"),
    KT_FOREIGNER_NO("KT_FOREIGNER_NO", "외국인등록번호 암호화정책"),
    KT_PASSPORT_NO("KT_PASSPORT_NO", "여권번호 암호화정책"),
    KT_FINANCE_NO("KT_FINANCE_NO", "금융정보 대표 암호화정책"),
    KT_CARD_NO("KT_CARD_NO", "카드번호 암호화정책"),
    KT_ACCOUNT_NO("KT_ACCOUNT_NO", "계좌번호 암호화정책"),
    KT_LOCATION_NO("KT_LOCATION_NO", "위치정보 암호화정책"),
    KT_BIO_NO("KT_BIO_NO", "바이오정보 암호화정책"),
    KT_ETC_2way("KT_ETC_2way", "기타항목 양방향 암호화정책"),
    KT_ETC_1way("KT_ETC_1way", "기타항목 일방향 암호화정책 "),
    KT_PASSWORD_NO("KT_PASSWORD_NO", "비밀번호 일방향 암호화정책"),
    KT_DEVICE_ID("KT_DEVICE_ID", "주요 개인정보(이름, 생년월일, 성별, 휴대폰번호, 이메일, 상세주소) "),
    KT_PERSONAL_INFO("KT_PERSONAL_INFO", "단말/USIM정보"),
    ;

    private final String columnName;
    private final String description;
}
