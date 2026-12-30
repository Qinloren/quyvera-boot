package com.zeeyeh.quyvera.model.enums;

import com.zeeyeh.quyvera.plugin.sdk.lifecycle.PluginState;
import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 插件状态枚举
 * @author Qinloren
 * @date 2026/12/30 14:04
 */
@Getter
@AllArgsConstructor
public enum PluginStatus implements BaseEnum {
    DISCOVERED(0, "discovered", "已发现"),
    LOADED(1, "loaded", "已加载"),
    ENABLED(2, "enabled", "已启用"),
    FAILED(3, "failed", "加载失败"),
    UNLOADED(4, "unloaded", "已卸载"),
    DISABLED(5, "disabled", "已禁用")
    ;

    private final Integer value;
    private final String data;
    private final String description;

    /**
     * 获取插件状态
     * @param state 插件运行时状态
     */
    public static PluginStatus fromState(PluginState state) {
        return state == null ? null : PluginStatus.valueOf(state.name());
    }

    /**
     * 获取插件运行时状态
     */
    public PluginState toState() {
        return PluginState.valueOf(this.name());
    }
}
