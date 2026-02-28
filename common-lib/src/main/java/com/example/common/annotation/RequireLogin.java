package com.example.common.annotation;

import java.lang.annotation.*;

/**
 * @deprecated Use @Authenticated instead.
 */
@Deprecated
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface RequireLogin {
    boolean required() default true;
}
