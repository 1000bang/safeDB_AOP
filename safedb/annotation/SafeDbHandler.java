package com.nmimo.safedb.annotation;

import com.nmimo.safedb.enums.SafeDbColumn;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface SafeDbHandler {
    /**
     * safeDb 암호화 정책 컬럼명
     * @return SafeDbColumn enum
     */
    SafeDbColumn column() default SafeDbColumn.KT_PERSONAL_INFO;
}
