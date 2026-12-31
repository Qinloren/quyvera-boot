package com.zeeyeh.quyvera.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 插件日志来源枚举
 * @author Qinloren
 * @date 2026/12/31 11:59
 */
@Getter
@AllArgsConstructor
public enum PluginLogSource implements BaseEnum {

    MANAGEMENT(0, "management", "宿主管理操作"),
    RUNTIME(1, "runtime", "插件运行时"),
    WEAVER(2, "weaver", "字节码转换框架"),
    PLUGIN(3, "plugin", "插件自身");

    private final Integer value;
    private final String data;
    private final String description;
}