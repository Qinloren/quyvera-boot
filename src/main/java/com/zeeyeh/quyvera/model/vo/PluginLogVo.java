package com.zeeyeh.quyvera.model.vo;

import com.alibaba.fastjson2.JSONObject;
import com.zeeyeh.quyvera.annotations.JsonId;
import com.zeeyeh.quyvera.annotations.JsonTimestamp;
import com.zeeyeh.quyvera.model.enums.PluginLogLevel;
import com.zeeyeh.quyvera.model.enums.PluginLogSource;
import com.zeeyeh.quyvera.model.enums.PluginLogType;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.OffsetDateTime;

/**
 * 插件操作及运行日志响应对象
 * @author Qinloren
 * @date 2026/12/31 12:24
 */
@Data
@AllArgsConstructor
public class PluginLogVo {

    /**
     * 日志主键ID
     */
    @JsonId
    private Long id;

    /**
     * 插件业务ID
     */
    private String pluginId;

    /**
     * 插件版本号
     */
    private String pluginVersion;

    /**
     * 日志来源
     */
    private PluginLogSource source;

    /**
     * 日志事件类型
     */
    private PluginLogType type;

    /**
     * 日志等级
     */
    private PluginLogLevel level;

    /**
     * 日志内容
     */
    private String message;

    /**
     * 异常堆栈
     */
    private String stackTrace;

    /**
     * 操作者用户ID
     */
    @JsonId
    private Long operatorId;

    /**
     * 操作是否成功
     */
    private Boolean success;

    /**
     * 执行耗时，单位毫秒
     */
    private Long duration;

    /**
     * 操作链路追踪ID
     */
    private String traceId;

    /**
     * 额外日志元数据
     */
    private JSONObject metadata;

    /**
     * 日志创建时间
     */
    @JsonTimestamp
    private OffsetDateTime createTime;
}
