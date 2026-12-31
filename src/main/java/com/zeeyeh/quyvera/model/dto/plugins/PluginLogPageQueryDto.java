package com.zeeyeh.quyvera.model.dto.plugins;

import com.zeeyeh.quyvera.model.dto.TimeRangeDto;
import com.zeeyeh.quyvera.model.enums.PluginLogLevel;
import com.zeeyeh.quyvera.model.enums.PluginLogSource;
import com.zeeyeh.quyvera.model.enums.PluginLogType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 插件日志分页查询参数。
 * @author Qinloren
 * @date 2026/12/31 12:41
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PluginLogPageQueryDto {

    /**
     * 插件业务ID。
     */
    @Size(max = 128, message = "插件ID长度不能超过128")
    private String pluginId;

    /**
     * 插件版本号。
     */
    @Size(max = 64, message = "插件版本号长度不能超过64")
    private String pluginVersion;

    /**
     * 日志来源。
     */
    private PluginLogSource source;

    /**
     * 日志事件类型。
     */
    private PluginLogType type;

    /**
     * 日志等级。
     */
    private PluginLogLevel level;

    /**
     * 操作是否成功。
     */
    private Boolean success;

    /**
     * 操作者ID。
     */
    @Positive(message = "操作者ID必须大于0")
    private Long operatorId;

    /**
     * 日志内容关键词。
     */
    @Size(max = 256, message = "关键词长度不能超过256")
    private String keyword;

    /**
     * 操作链路追踪ID。
     */
    @Size(max = 64, message = "链路追踪ID长度不能超过64")
    private String traceId;

    /**
     * 查询创建时间。
     */
    @Valid
    private TimeRangeDto createTime;

    /**
     * 排序字段。
     */
    @Builder.Default
    @NotBlank(message = "排序字段不能为空")
    @Pattern(
            regexp = "^(createTime|duration|id)$",
            message = "不支持的排序字段"
    )
    private String sort = "createTime";

    /**
     * 排序方向。
     */
    @Builder.Default
    @NotBlank(message = "排序方向不能为空")
    @Pattern(
            regexp = "^(asc|desc)$",
            message = "不支持的排序方向"
    )
    private String order = "desc";

    /**
     * 页码。
     */
    @Builder.Default
    @Min(value = 1, message = "页码必须大于0")
    private long pageNumber = 1;

    /**
     * 每页记录数。
     */
    @Builder.Default
    @Min(value = 1, message = "每页大小至少为1")
    @Max(value = 100, message = "每页大小不能超过100")
    private long pageSize = 10;
}