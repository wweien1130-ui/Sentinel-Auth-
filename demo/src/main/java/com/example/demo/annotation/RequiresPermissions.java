package com.example.demo.annotation;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * 权限验证注解
 * 用于标记需要特定权限才能访问的接口
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequiresPermissions {
    
    /**
     * 需要的权限码
     */
    String[] value() default {};
    
    /**
     * 逻辑关系：AND(所有权限都需要) OR(任一权限即可)
     */
    Logical logical() default Logical.OR;
    
    enum Logical {
        AND, OR
    }
}