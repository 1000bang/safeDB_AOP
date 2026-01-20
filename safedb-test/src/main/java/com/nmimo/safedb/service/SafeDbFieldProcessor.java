package com.nmimo.safedb.service;

import com.nmimo.safedb.SafeDbContainer;
import com.nmimo.safedb.annotation.SafeDbHandler;
import com.nmimo.safedb.exception.SafeDbFieldAccessException;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * SafeDb 필드 암호화/복호화 처리 클래스
 * Spring AOP 없이 직접 사용 가능
 */
public class SafeDbFieldProcessor {

    private final MockSafeDbService safeDbService;
    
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

    public SafeDbFieldProcessor() {
        this.safeDbService = new MockSafeDbService();
    }

    /**
     * 객체의 필드를 암호화
     */
    public void encryptFields(Object obj) {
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
                    System.out.println("Encrypted field: " + fieldInfo.field.getName() + " = " + fieldInfo.columnName);
                }
            } catch (IllegalAccessException e) {
                String errorMsg = String.format("필드 접근 실패 - 클래스: %s, 필드: %s", 
                    clazz.getName(), fieldInfo.field.getName());
                throw new SafeDbFieldAccessException(errorMsg, e);
            } catch (Exception e) {
                String errorMsg = String.format("암호화 처리 실패 - 클래스: %s, 필드: %s", 
                    clazz.getName(), fieldInfo.field.getName());
                throw new SafeDbFieldAccessException(errorMsg, e);
            }
        }
    }

    /**
     * 객체의 필드를 복호화
     */
    public void decryptFields(Object obj) {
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
                    System.out.println("Decrypted field: " + fieldInfo.field.getName() + " = " + fieldInfo.columnName);
                }
            } catch (IllegalAccessException e) {
                String errorMsg = String.format("필드 접근 실패 - 클래스: %s, 필드: %s", 
                    clazz.getName(), fieldInfo.field.getName());
                throw new SafeDbFieldAccessException(errorMsg, e);
            } catch (Exception e) {
                String errorMsg = String.format("복호화 처리 실패 - 클래스: %s, 필드: %s", 
                    clazz.getName(), fieldInfo.field.getName());
                throw new SafeDbFieldAccessException(errorMsg, e);
            }
        }
    }

    /**
     * 클래스의 SafeDbHandler 어노테이션이 있는 필드 정보를 캐시에서 가져오거나 생성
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
     * Collection의 모든 요소를 암호화
     */
    public void encryptCollection(Collection<?> collection) {
        if (collection == null) {
            return;
        }
        for (Object item : collection) {
            if (item != null) {
                encryptFields(item);
            }
        }
    }

    /**
     * Collection의 모든 요소를 복호화
     */
    public void decryptCollection(Collection<?> collection) {
        if (collection == null) {
            return;
        }
        for (Object item : collection) {
            if (item != null) {
                decryptFields(item);
            }
        }
    }
}
