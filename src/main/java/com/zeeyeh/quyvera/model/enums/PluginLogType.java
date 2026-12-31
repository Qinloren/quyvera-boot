package com.zeeyeh.quyvera.model.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 插件日志事件类型枚举
 * @author Qinloren
 * @date 2026/12/31 11:59
 */
@Getter
@AllArgsConstructor
public enum PluginLogType implements BaseEnum {

    INSTALL(0, "install", "安装插件"),
    UNINSTALL(1, "uninstall", "卸载插件"),
    ENABLE(2, "enable", "启用插件"),
    DISABLE(3, "disable", "禁用插件"),
    RELOAD(4, "reload", "重新加载插件"),
    UPDATE(5, "update", "更新插件"),
    DISCOVER(6, "discover", "发现插件"),
    LOAD(7, "load", "加载插件"),
    UNLOAD(8, "unload", "释放插件"),
    KEY_IMPORT(9, "key_import", "导入解密密钥"),
    TRUST_IMPORT(10, "trust_import", "导入可信签名公钥"),
    KEY_REVOKE(11, "key_revoke", "撤销密钥"),
    VERIFY(12, "verify", "验证插件分发包"),
    TRANSFORM(13, "transform", "字节码转换"),
    ROLLBACK(14, "rollback", "字节码回滚"),
    SYNCHRONIZE(15, "synchronize", "同步插件状态"),
    CONFIG_UPDATE(16, "config_update", "更新插件配置"),
    MESSAGE(17, "message", "普通运行日志");

    private final Integer value;
    private final String data;
    private final String description;
}