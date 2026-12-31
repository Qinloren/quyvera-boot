package com.zeeyeh.quyvera.model.dto.plugins;

import com.alibaba.fastjson2.JSONObject;
import com.zeeyeh.quyvera.model.enums.PluginLogLevel;
import com.zeeyeh.quyvera.model.enums.PluginLogSource;
import com.zeeyeh.quyvera.model.enums.PluginLogType;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.OffsetDateTime;

/**
 * 插件日志创建参数。
 * @author Qinloren
 * @date 2026/12/31 12:40
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PluginLogCreateDto {

    /**
     * 插件业务ID。
     */
    @Pattern(
            regexp = "^[a-zA-Z0-9][a-zA-Z0-9._-]{0,127}$",
            message = "插件ID格式不合法"
    )
    private String pluginId;

    /**
     * 插件版本号。
     */
    @Size(max = 64, message = "插件版本号长度不能超过64")
    private String pluginVersion;

    /**
     * 日志来源。
     */
    @NotNull(message = "日志来源不能为空")
    private PluginLogSource source;

    /**
     * 日志事件类型。
     */
    @NotNull(message = "日志事件类型不能为空")
    private PluginLogType type;

    /**
     * 日志等级。
     */
    @Builder.Default
    @NotNull(message = "日志等级不能为空")
    private PluginLogLevel level = PluginLogLevel.INFO;

    /**
     * 日志内容。
     */
    @NotBlank(message = "日志内容不能为空")
    @Size(max = 8192, message = "日志内容长度不能超过8192")
    private String message;

    /**
     * 异常堆栈。
     */
    @ToString.Exclude
    @Size(max = 65536, message = "异常堆栈长度不能超过65536")
    private String stackTrace;

    /**
     * 操作者用户ID。
     */
    @Positive(message = "操作者ID必须大于0")
    private Long operatorId;

    /**
     * 操作是否成功。
     */
    private Boolean success;

    /**
     * 执行耗时，单位毫秒。
     */
    @PositiveOrZero(message = "执行耗时不能小于0")
    private Long duration;

    /**
     * 操作链路追踪ID。
     */
    @Size(max = 64, message = "链路追踪ID长度不能超过64")
    private String traceId;

    /**
     * 额外日志元数据。
     */
    @ToString.Exclude
    @Builder.Default
    private JSONObject metadata = new JSONObject();

    /**
     * 日志实际产生时间。
     */
    private OffsetDateTime createTime;
}