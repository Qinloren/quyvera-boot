package com.zeeyeh.quyvera.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.ToString;

import java.util.Map;

/**
 * 插件配置视图对象。
 * @author Qinloren
 * @date 2026/12/31 19:30
 */
@Data
@AllArgsConstructor
public class PluginConfigVo {

    /**
     * 插件Id。
     */
    private String pluginId;

    /**
     * 插件声明的默认配置。
     */
    @ToString.Exclude
    private Map<String, Object> defaultConfig;

    /**
     * 用户自定义配置。
     */
    @ToString.Exclude
    private Map<String, Object> customConfig;

    /**
     * 当前生效配置。
     */
    @ToString.Exclude
    private Map<String, Object> effectiveConfig;
}