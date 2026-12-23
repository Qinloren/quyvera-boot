package com.zeeyeh.quyvera.util;

import com.zeeyeh.quyvera.exceptions.BusinessException;
import com.zeeyeh.quyvera.model.constant.ErrorCode;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.function.Supplier;

/**
 * 业务断言工具类
 * @author Qinloren
 * @date 2026/12/21 15:00
 */
@NoArgsConstructor(access = AccessLevel.PRIVATE)
public class BusinessAsserts {

    /**
     * 业务断言
     * @param condition 条件
     * @param exceptionSupplier 异常提供者
     */
    public static void check(boolean condition, Supplier<? extends BusinessException> exceptionSupplier) {
        if (condition) {
            throw exceptionSupplier.get();
        }
    }

    /**
     * 业务断言
     * @param condition 条件
     * @param errorCode 错误定义
     */
    public static void check(boolean condition, ErrorCode errorCode) {
        if (condition) {
            throw new BusinessException(errorCode);
        }
    }

    /**
     * 业务断言
     * @param condition 条件
     * @param code 错误码
     * @param key 错误消息键
     */
    public static void check(boolean condition, Integer code, String key) {
        if (condition) {
            throw new BusinessException(code, key);
        }
    }
}
