package com.example.demo.annotation;


import java.lang.annotation.*;

/**
 * 系统日志注解
 * 用于标记需要记录系统日志的方法
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface SystemLog {

    /**
     * 操作描述
     */
    String value() default "";

    SystemLogType logType() default SystemLogType.SYSTEM_SETTINGS; // 登录、修改密码、安全设置、系统设置

}