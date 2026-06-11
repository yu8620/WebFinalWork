package org.example.webfinalwork.config;

import java.lang.annotation.*;

/**
 * 管理员权限注解
 * 使用方法：在 Controller 方法上添加 @RequireAdmin
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RequireAdmin {
}