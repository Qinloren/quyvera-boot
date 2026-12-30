package com.zeeyeh.quyvera.plugin.sdk.transform;

/**
 * 插件转换规则提供者.
 *
 * @author Qinloren
 * @date 2026/12/29 13:11
 */
@FunctionalInterface
public interface PatchProvider {
    /**
     * 注册插件的全部转换规则.
     * @param registrar 转换规则注册器
     */
    void register(PatchRegistrar registrar) throws Exception;
}
