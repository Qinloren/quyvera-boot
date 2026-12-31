package com.zeeyeh.quyvera.model.domain;

import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zeeyeh.quyvera.handler.Fastjson2JsonbTypeHandler;
import com.zeeyeh.quyvera.model.enums.PluginLogLevel;
import com.zeeyeh.quyvera.model.enums.PluginLogSource;
import com.zeeyeh.quyvera.model.enums.PluginLogType;
import lombok.Data;
import org.apache.ibatis.type.JdbcType;

import java.io.Serial;
import java.io.Serializable;
import java.time.OffsetDateTime;

/**
 * 插件操作及运行日志表
 */
@TableName(value ="qy_plugin_logs")
@Data
public class PluginLog implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 日志主键ID
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 插件业务ID
     */
    @TableField(value = "plugin_id")
    private String pluginId;

    /**
     * 插件版本号
     */
    @TableField(value = "plugin_version")
    private String pluginVersion;

    /**
     * 日志来源
     */
    @TableField(value = "source")
    private PluginLogSource source;

    /**
     * 日志事件类型
     */
    @TableField(value = "type")
    private PluginLogType type;

    /**
     * 日志等级
     */
    @TableField(value = "level")
    private PluginLogLevel level;

    /**
     * 日志内容
     */
    @TableField(value = "message")
    private String message;

    /**
     * 异常堆栈
     */
    @TableField(value = "stack_trace")
    private String stackTrace;

    /**
     * 操作者用户ID
     */
    @TableField(value = "operator_id")
    private Long operatorId;

    /**
     * 操作是否成功
     */
    @TableField(value = "success")
    private Boolean success;

    /**
     * 执行耗时，单位毫秒
     */
    @TableField(value = "duration")
    private Long duration;

    /**
     * 操作链路追踪ID
     */
    @TableField(value = "trace_id")
    private String traceId;

    /**
     * 额外日志元数据
     */
    @TableField(value = "metadata", jdbcType = JdbcType.OTHER, typeHandler = Fastjson2JsonbTypeHandler.class)
    private JSONObject metadata;

    /**
     * 日志创建时间
     */
    @TableField(value = "create_time")
    private OffsetDateTime createTime;
}