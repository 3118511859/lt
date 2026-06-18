package com.example.lt.annotation;

import java.lang.annotation.*;

@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface Idempotent {
    // token 过期时间 秒
    int expire() default 60;
    // 重复提交提示
    String msg() default "请勿重复提交";
}