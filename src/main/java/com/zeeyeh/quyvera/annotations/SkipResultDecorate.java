package com.zeeyeh.quyvera.annotations;

import java.lang.annotation.*;

/**
 * 跳过统一结果过敏装饰
 * @author Qinloren
 * @date 2026/12/22 00:31
 */
@Target({
        ElementType.METHOD,
        ElementType.TYPE
})
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface SkipResultDecorate {
}
