package com.zeeyeh.quyvera.security.decorate;

import tools.jackson.databind.JsonNode;

/**
 * 字段过敏处理接口
 */
public interface FieldDecorator {
    /**
     * 是否使用此过敏装饰器
     * @param meta 字段元信息
     * @return 是否使用
     */
    boolean applies(FieldMeta meta);

    /**
     * 过敏处理逻辑
     * @param fieldMeta 字段元信息
     * @param value 字段值
     * @param context 字段上下文
     * @return 字段信息
     */
    JsonNode decorate(FieldMeta fieldMeta, JsonNode value, DecoratorContext context);
}
