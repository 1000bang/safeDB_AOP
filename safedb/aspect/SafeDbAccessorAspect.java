package com.nmimo.safedb.aspect;

import com.nmimo.safedb.SafeDbContainer;
import com.nmimo.safedb.annotation.SafeDbHandler;
import com.nmimo.safedb.exception.SafeDbFieldAccessException;
import com.nmimo.safedb.service.SafeDbService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@RequiredArgsConstructor
@Aspect
@Component
public class SafeDbAccessorAspect {

    @Pointcut("execution(* com.nmimo.data.*.mapper.*.find*(..)) ||" +
            "execution(* com.nmimo.data.*.mapper.*.select*(..)) ||" +
            "execution(* com.nmimo.data.*.mapper.*.get*(..))")
    public void select() {/* select point cut*/}

    @Pointcut("execution(* com.nmimo.data.*.mapper.*.insert*(..)) ||" +
            "execution(* com.nmimo.data.*.mapper.*.update*(..))")
    public void upsert() {/* upsert point cut*/}

    private final SafeDbService safeDbService;
    
    // 성능 최적화: Field 캐싱
    private final ConcurrentHashMap<Class<?>, List<FieldInfo>> fieldCache = new ConcurrentHashMap<>();
    
    /**
     * 필드 정보를 담는 내부 클래스
     */
    private static class FieldInfo {
        final Field field;
        final String columnName;
        
        FieldInfo(Field field, String columnName) {
            this.field = field;
            this.columnName = columnName;
            this.field.setAccessible(true);
        }
    }

    @Around("upsert()")
    public Object encryptBeforeSave(ProceedingJoinPoint pjp) throws Throwable {
        Object[] args = pjp.getArgs();
        if (args == null || args.length == 0) {
            return pjp.proceed(args);
        }

        if (!supports(args)) {
            return pjp.proceed(args);
        }

        try {
            for (Object arg : args) {
                if (arg != null) {
                    processForEncryption(arg);
                }
            }
        } catch (Exception e) {
            log.error("암호화 처리 중 오류 발생", e);
            throw e;
        }

        return pjp.proceed(args);
    }
    
    /**
     * 암호화를 위한 객체 처리
     */
    private void processForEncryption(Object arg) {
        if (arg instanceof Collection<?> collection) {
            for (Object item : collection) {
                if (item != null) {
                    encryptFields(item);
                }
            }
        } else if (arg instanceof Map<?, ?> map) {
            List<Object> supportedKeys = getSupportedKeys(map);
            for (Object key : supportedKeys) {
                Object value = map.get(key);
                if (value != null) {
                    encryptFields(value);
                }
            }
        } else {
            encryptFields(arg);
        }
    }

    @Around("select()")
    public Object decryptAfterFind(ProceedingJoinPoint pjp) throws Throwable {
        Object result = pjp.proceed();

        if (result == null) {
            return result;
        }

        if (!supports(result)) {
            return result;
        }

        try {
            processForDecryption(result);
        } catch (Exception e) {
            log.error("복호화 처리 중 오류 발생", e);
            throw e;
        }

        return result;
    }
    
    /**
     * 복호화를 위한 객체 처리
     */
    private void processForDecryption(Object result) {
        if (result instanceof Collection<?> collection) {
            for (Object item : collection) {
                if (item != null) {
                    decryptFields(item);
                }
            }
        } else if (result instanceof Map<?, ?> map) {
            List<Object> supportedKeys = getSupportedKeys(map);
            for (Object key : supportedKeys) {
                Object value = map.get(key);
                if (value != null) {
                    decryptFields(value);
                }
            }
        } else {
            decryptFields(result);
        }
    }

    private boolean supports(Object[] objects) {
        if (objects == null || objects.length == 0) {
            return false;
        }

        for (Object object : objects) {
            if (object != null && supports(object)) {
                return true;
            }
        }
        return false;
    }

    private boolean supports(Object target) {
        if (target == null) {
            return false;
        }
        Class<?> clazz = target.getClass();

        // SafeDb 인터페이스 구현한 경우
        if (SafeDbContainer.class.isAssignableFrom(clazz)) {
            return hasSafeDbHandlerAnnotation(clazz);
        }
        
        // 리스트 타입인 경우
        if (target instanceof Collection<?> collection) {
            if (collection.isEmpty()) {
                return false;
            }
            return supports(collection.iterator().next());
        }
        
        // Map 타입인 경우
        if (target instanceof Map<?, ?> map) {
            if (map.isEmpty()) {
                return false;
            }
            // Map은 여러 클래스가 value로 들어갈 수 있으므로
            // 하나라도 support되는 key가 있으면 true
            for (Object value : map.values()) {
                if (value != null && supports(value)) {
                    return true;
                }
            }
            return false;
        }

        return false;
    }

    /**
     * 클래스에 SafeDbHandler 어노테이션이 있는지 확인
     * @param clazz 클래스
     * @return SafeDbHandler 어노테이션이 있는지 여부
     */
    private boolean hasSafeDbHandlerAnnotation(Class<?> clazz) {
        // 캐시에서 확인
        if (fieldCache.containsKey(clazz)) {
            return !fieldCache.get(clazz).isEmpty();
        }
        
        Field[] fields = clazz.getDeclaredFields();
        for (Field field : fields) {
            if (field.isAnnotationPresent(SafeDbHandler.class)) {
                return true;
            }
        }
        return false;
    }
    
    /**
     * 클래스의 SafeDbHandler 어노테이션이 있는 필드 정보를 캐시에서 가져오거나 생성
     * @param clazz 클래스
     * @return 필드 정보 리스트
     */
    private List<FieldInfo> getFieldInfos(Class<?> clazz) {
        return fieldCache.computeIfAbsent(clazz, k -> {
            List<FieldInfo> fieldInfos = new ArrayList<>();
            Field[] fields = clazz.getDeclaredFields();
            
            for (Field field : fields) {
                if (field.isAnnotationPresent(SafeDbHandler.class)) {
                    SafeDbHandler annotation = field.getAnnotation(SafeDbHandler.class);
                    String columnName = annotation.column().getColumnName();
                    fieldInfos.add(new FieldInfo(field, columnName));
                }
            }
            
            return fieldInfos;
        });
    }

    /**
     * Map에서 support되는 key들을 추출
     * @param map Map 객체
     * @return support되는 key 리스트
     */
    private List<Object> getSupportedKeys(Map<?, ?> map) {
        List<Object> supportedKeys = new ArrayList<>();
        for (Map.Entry<?, ?> entry : map.entrySet()) {
            Object key = entry.getKey();
            Object value = entry.getValue();
            if (value != null && supports(value)) {
                supportedKeys.add(key);
            }
        }
        return supportedKeys;
    }


    /**
     * 객체의 SafeDbHandler 어노테이션이 있는 필드를 암호화
     * Note: 중첩구조는 처리하지 않음
     * @param obj 암호화할 객체
     */
    private void encryptFields(Object obj) {
        if (obj == null) {
            return;
        }
        
        if (!(obj instanceof SafeDbContainer)) {
            return;
        }

        Class<?> clazz = obj.getClass();
        List<FieldInfo> fieldInfos = getFieldInfos(clazz);

        for (FieldInfo fieldInfo : fieldInfos) {
            try {
                Object value = fieldInfo.field.get(obj);

                if (value instanceof String plainText && !plainText.isEmpty()) {
                    String encrypted = safeDbService.encrypt(fieldInfo.columnName, plainText);
                    fieldInfo.field.set(obj, encrypted);
                    log.debug("Encrypted field: {} = {}", fieldInfo.field.getName(), fieldInfo.columnName);
                }
            } catch (IllegalAccessException e) {
                String errorMsg = String.format("필드 접근 실패 - 클래스: %s, 필드: %s", 
                    clazz.getName(), fieldInfo.field.getName());
                log.error(errorMsg, e);
                throw new SafeDbFieldAccessException(errorMsg, e);
            } catch (Exception e) {
                String errorMsg = String.format("암호화 처리 실패 - 클래스: %s, 필드: %s", 
                    clazz.getName(), fieldInfo.field.getName());
                log.error(errorMsg, e);
                throw new SafeDbFieldAccessException(errorMsg, e);
            }
        }
    }


    /**
     * 객체의 SafeDbHandler 어노테이션이 있는 필드를 복호화
     * Note: 중첩구조는 처리하지 않음
     * @param obj 복호화할 객체
     */
    private void decryptFields(Object obj) {
        if (obj == null) {
            return;
        }
        
        if (!(obj instanceof SafeDbContainer)) {
            return;
        }

        Class<?> clazz = obj.getClass();
        List<FieldInfo> fieldInfos = getFieldInfos(clazz);

        for (FieldInfo fieldInfo : fieldInfos) {
            try {
                Object value = fieldInfo.field.get(obj);

                if (value instanceof String encryptedText && !encryptedText.isEmpty()) {
                    String decrypted = safeDbService.decrypt(fieldInfo.columnName, encryptedText);
                    fieldInfo.field.set(obj, decrypted);
                    log.debug("Decrypted field: {} = {}", fieldInfo.field.getName(), fieldInfo.columnName);
                }
            } catch (IllegalAccessException e) {
                String errorMsg = String.format("필드 접근 실패 - 클래스: %s, 필드: %s", 
                    clazz.getName(), fieldInfo.field.getName());
                log.error(errorMsg, e);
                throw new SafeDbFieldAccessException(errorMsg, e);
            } catch (Exception e) {
                String errorMsg = String.format("복호화 처리 실패 - 클래스: %s, 필드: %s", 
                    clazz.getName(), fieldInfo.field.getName());
                log.error(errorMsg, e);
                throw new SafeDbFieldAccessException(errorMsg, e);
            }
        }
    }
}
