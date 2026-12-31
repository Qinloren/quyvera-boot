package com.zeeyeh.quyvera.convert;

import com.zeeyeh.quyvera.model.enums.BaseEnum;

import org.springframework.core.convert.converter.Converter;
import org.springframework.core.convert.converter.ConverterFactory;

/**
 * 数据库枚举请求参数转换工厂。
 * @author Qinloren
 * @date 2026/12/31 19:01
 */
public class BaseEnumConverterFactory implements ConverterFactory<String, BaseEnum> {

    @Override
    public <T extends BaseEnum> Converter<String, T> getConverter(Class<T> targetType) {
        if (!targetType.isEnum()) {
            throw new IllegalArgumentException("目标类型不是枚举类型");
        }
        return source -> convertValue(source, targetType);
    }

    /**
     * 根据枚举value转换请求参数。
     * @param source 请求参数
     * @param targetType 目标枚举类型
     * @param <T> 枚举类型
     * @return 对应枚举对象
     */
    private static <T extends BaseEnum> T convertValue(String source, Class<T> targetType) {
        int value;
        try {
            value = Integer.parseInt(source.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("枚举参数必须为整数", e);
        }
        for (T item : targetType.getEnumConstants()) {
            if (Integer.valueOf(value).equals(item.getValue())) {
                return item;
            }
        }
        throw new IllegalArgumentException("非法枚举值: " + targetType.getSimpleName());
    }
}