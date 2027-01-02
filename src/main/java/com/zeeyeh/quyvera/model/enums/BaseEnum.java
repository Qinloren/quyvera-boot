package com.zeeyeh.quyvera.model.enums;

import cn.hutool.core.util.StrUtil;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Arrays;

/**
 * 统用数据库枚举类接口
 */
public interface BaseEnum {

    /**
     * 获取枚举int值
     */
    @JsonValue
    Integer getValue();

    /**
     * 获取数据库枚举值
     */
    String getData();

    /**
     * 根据value获取枚举对象
     * @param enumClass 枚举类
     * @param value value
     * @return 枚举对象
     * @param <E> 枚举类型
     */
    static <E extends Enum<E> & BaseEnum> E fromValue(Class<E> enumClass, Integer value) {
        if (value == null) {
            return null;
        }
        return Arrays.stream(enumClass.getEnumConstants())
                .filter(item -> value.equals(item.getValue()))
                .findFirst()
                .orElse(null);
    }

    /**
     * 根据value获取枚举对象
     * @param enumClass 枚举类
     * @param data 数据库枚举值
     * @return 枚举对象
     * @param <E> 枚举类型
     */
    static <E extends Enum<E> & BaseEnum> E fromData(Class<E> enumClass, String data) {
        if (StrUtil.isBlank(data)) {
            return null;
        }
        return Arrays.stream(enumClass.getEnumConstants())
                .filter(item -> StrUtil.equals(data, item.getData()))
                .findFirst()
                .orElse(null);
    }
}
