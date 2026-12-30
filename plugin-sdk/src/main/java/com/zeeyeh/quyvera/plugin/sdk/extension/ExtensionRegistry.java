package com.zeeyeh.quyvera.plugin.sdk.extension;

import java.util.List;

/**
 * 插件扩展注册中心.
 * @author Qinloren
 * @date 2026/12/29 12:50
 */
public interface ExtensionRegistry {

    /**
     * 注册插件扩展.
     * @param extensionType 插件扩展类型
     * @param extension 插件扩展
     * @param <T> 插件扩展类型
     */
    <T extends ExtensionPoint> void register(Class<T> extensionType, T extension);

    /**
     * 获取插件扩展.
     * @param extensionType 插件扩展类型
     * @return 最早注册的已启用扩展，无扩展时返回null
     * @param <T> 插件扩展类型
     */
    <T extends ExtensionPoint> T getExtension(Class<T> extensionType);

    /** 获取全部已启用扩展的代理. */
    <T extends ExtensionPoint> List<T> getExtensions(Class<T> extensionType);
}
