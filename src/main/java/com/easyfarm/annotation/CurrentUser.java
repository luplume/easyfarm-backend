package com.easyfarm.annotation;

import java.lang.annotation.*;

/**
 * 用于标记当前用户信息的注解
 * 可以直接在控制器方法参数上使用，自动注入当前登录用户信息
 */
@Target(ElementType.PARAMETER)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface CurrentUser {
    
    /**
     * 是否必须有值，默认true
     */
    boolean required() default true;
}
