package com.zeeyeh.quyvera.plugin.sdk.transform;

/**
 * 插件转换规则注册器.
 * 每个插件拥有独立的注册作用域
 * @author Qinloren
 * @date 2026/12/29 13:10
 */
public interface PatchRegistrar {

    /**
     * 注册转换规则.
     * @param definition 转换定义
     */
    void register(PatchDefinition definition);
}
