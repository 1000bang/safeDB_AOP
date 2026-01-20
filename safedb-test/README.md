# SafeDB 테스트 프로젝트

Spring Framework AOP를 사용한 SafeDB 암호화/복호화 테스트 프로젝트입니다.

## 프로젝트 구조

```
safedb-test/
├── pom.xml
├── README.md
└── src/
    ├── main/java/com/nmimo/safedb/
    │   ├── annotation/          # @SafeDbHandler 어노테이션
    │   ├── enums/               # SafeDbColumn 열거형
    │   ├── example/             # 예제 DTO
    │   ├── exception/           # 커스텀 예외
    │   └── service/             # SafeDbFieldProcessor, MockSafeDbService
    └── test/java/com/nmimo/safedb/
        └── SafeDbFieldProcessorTest.java  # 테스트 클래스
```

## 실행 방법

### Maven으로 테스트 실행

```bash
# 모든 테스트 실행
mvn test

# AOP 테스트만 실행
mvn test -Dtest=SafeDbAopTest

# 순수 Java 테스트만 실행
mvn test -Dtest=SafeDbFieldProcessorTest

# 특정 테스트 메서드만 실행
mvn test -Dtest=SafeDbAopTest#testAopEncryptDecryptSingleObject
```

### IDE에서 실행

1. **AOP 테스트**: `SafeDbAopTest.java` 파일 열기
2. **순수 Java 테스트**: `SafeDbFieldProcessorTest.java` 파일 열기
3. 각 테스트 메서드 옆의 실행 버튼 클릭
4. 또는 클래스 레벨에서 모든 테스트 실행

## 테스트 내용

### AOP 테스트 (SafeDbAopTest)

Spring AOP를 사용한 실제 동작 테스트:

1. **단일 객체 암호화/복호화**
   - Mapper 메서드 호출 시 AOP가 자동으로 암호화/복호화 처리
   - `insertAccount()` 호출 전 자동 암호화
   - `findAccountById()` 호출 후 자동 복호화

2. **Collection 처리**
   - 여러 객체를 저장/조회할 때 각각 AOP 처리

3. **Map 처리**
   - Map의 value로 들어있는 객체들도 AOP 처리

4. **Field 캐싱 성능 테스트**
   - 1000건 처리 시 AOP와 Field 캐싱 효과 확인

### 순수 Java 테스트 (SafeDbFieldProcessorTest)

Spring 없이 직접 메서드 호출 테스트:

1. **단일 객체 암호화/복호화**
   - `SafeDbFieldProcessor`를 직접 사용

2. **Collection 처리**
   - `encryptCollection()`, `decryptCollection()` 메서드 사용

3. **Map 처리**
   - Map의 value를 직접 처리

4. **null 값 처리**
   - null 값이 있어도 예외 없이 처리

5. **Field 캐싱 성능 테스트**
   - 1000건 처리 시 성능 확인

## 주요 클래스

### SafeDbAccessorAspect
- Spring AOP Aspect 클래스
- Mapper 메서드 호출을 가로채서 암호화/복호화 처리
- `@Around` 어노테이션으로 `insert*`, `update*`, `find*`, `select*`, `get*` 메서드 감지

### AccountMapper
- 테스트용 Mapper 구현체
- 메모리에 데이터 저장 (실제 DB 없이 테스트)
- AOP가 이 메서드 호출을 가로채서 처리

### SafeDbFieldProcessor
- Spring AOP 없이 직접 사용 가능한 필드 처리 클래스
- `encryptFields()`: 객체의 필드 암호화
- `decryptFields()`: 객체의 필드 복호화
- `encryptCollection()`: Collection의 모든 요소 암호화
- `decryptCollection()`: Collection의 모든 요소 복호화

### MockSafeDbService
- 실제 SafeDB SDK 없이 테스트 가능한 Mock 서비스
- 암호화 형식: `[ENCRYPTED:columnName:data]`
- 복호화: 암호화 형식에서 원본 추출

## 예상 출력

테스트 실행 시 다음과 같은 출력을 확인할 수 있습니다:

```
=== 원본 데이터 ===
accountNumber: 1234567890123456
cardNumber: 1234-5678-9012-3456
identityNumber: 123456-1234567

Mock 암호화 - columnName: ACCOUNT_NO, original: 1234567890123456, encrypted: [ENCRYPTED:ACCOUNT_NO:1234567890123456]
Encrypted field: accountNumber = ACCOUNT_NO

=== 암호화 후 ===
accountNumber: [ENCRYPTED:ACCOUNT_NO:1234567890123456]
cardNumber: [ENCRYPTED:CARD_NO:1234-5678-9012-3456]
identityNumber: [ENCRYPTED:IDENTITY_NO:123456-1234567]

Mock 복호화 - columnName: ACCOUNT_NO, encrypted: [ENCRYPTED:ACCOUNT_NO:1234567890123456], decrypted: 1234567890123456
Decrypted field: accountNumber = ACCOUNT_NO

=== 복호화 후 ===
accountNumber: 1234567890123456
cardNumber: 1234-5678-9012-3456
identityNumber: 123456-1234567
```

## 의존성

- **Spring Framework**: AOP 지원
- **AspectJ**: AOP 구현
- **JUnit 5**: 테스트 프레임워크
- **Spring Test**: Spring 컨텍스트 테스트 지원
- **Mockito**: Mock 객체 생성 (향후 확장용)
- **Lombok**: 코드 간소화
- **SLF4J**: 로깅

## 특징

1. **Spring AOP 사용**: 실제 프로덕션 환경과 동일한 방식으로 테스트
2. **실제 SDK 없이 테스트**: Mock 서비스로 테스트 가능
3. **Field 캐싱**: 성능 최적화 적용
4. **다양한 테스트 케이스**: 단일 객체, Collection, Map 등
5. **두 가지 테스트 방식**: AOP 테스트와 순수 Java 테스트 모두 제공