package com.zeeyeh.quyvera.security.decorate;

import lombok.AllArgsConstructor;
import lombok.Data;
import tools.jackson.databind.JsonNode;

/**
 * 字段元信息
 * @author Qinloren
 * @date 2026/12/22 00:34
 */
@Data
@AllArgsConstructor
public class FieldMeta {

    /**
     * 字段名
     */
    private String name;

    /**
     * 字段路径
     */
    private String path;

    /**
     * 字段值
     */
    private JsonNode value;
}
