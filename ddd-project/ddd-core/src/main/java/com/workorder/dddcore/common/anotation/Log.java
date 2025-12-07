package com.workorder.dddcore.common.anotation;

import java.lang.annotation.*;

/**
 * 日志注解
 */

import java.lang.annotation.*;

/**
 * 系统日志注解
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Log {

    /**
     * 模块名称
     */
    String module() default "";

    /**
     * 操作内容
     */
    String content() default "";

    /**
     * 是否保存请求参数
     */
    boolean saveRequest() default true;

    /**
     * 是否保存响应参数
     */
    boolean saveResponse() default true;

    /**
     * 是否异步保存
     */
    boolean async() default true;

    /**
     * 是否记录执行时间
     */
    boolean recordTime() default true;
}