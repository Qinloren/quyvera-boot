package com.zeeyeh.quyvera.annotations;

import java.lang.annotation.*;

/**
 * 跳过响应统一结构包装
 * @author Qinloren
 * @date 2026/12/22 00:30
 */
@Target({
        ElementType.METHOD,
        ElementType.TYPE
})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface SkipResultWrapper {
}
