package com.zeeyeh.quyvera.model.dto.plugins;

import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.ToString;

import java.util.Map;

/**
 * 插件配置修改参数。
 * @author Qinloren
 * @date 2026/12/31 19:30
 */
@Data
public class PluginConfigUpdateDto {

    /**
     * 插件用户配置。
     */
    @NotNull(message = "插件配置不能为空")
    @ToString.Exclude
    private Map<String, Object> config;
}
