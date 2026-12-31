package com.zeeyeh.quyvera.plugin.sdk.logging;

/**
 * 插件运行日志类型。
 * @author Qinloren
 * @date 2026/12/31 16:54
 */
public enum PluginLogType {
    INSTALL,
    UNINSTALL,
    ENABLE,
    DISABLE,
    RELOAD,
    UPDATE,
    DISCOVER,
    LOAD,
    UNLOAD,
    KEY_IMPORT,
    TRUST_IMPORT,
    KEY_REVOKE,
    VERIFY,
    TRANSFORM,
    ROLLBACK,
    SYNCHRONIZE,
    CONFIG_UPDATE,
    MESSAGE
}