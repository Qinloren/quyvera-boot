package com.zeeyeh.quyvera.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 插件日志级别枚举
 * @author Qinloren
 * @date 2026/12/31 12:00
 */
@Getter
@AllArgsConstructor
public enum PluginLogLevel implements BaseEnum {

    TRACE(0, "trace", "跟踪信息"),
    DEBUG(1, "debug", "调试信息"),
    INFO(2, "info", "普通信息"),
    WARN(3, "warn", "警告信息"),
    ERROR(4, "error", "错误信息");

    private final Integer value;
    private final String data;
    private final String description;
}