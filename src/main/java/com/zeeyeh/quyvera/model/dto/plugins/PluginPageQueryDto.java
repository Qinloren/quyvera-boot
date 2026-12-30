package com.zeeyeh.quyvera.model.dto.plugins;

import com.zeeyeh.quyvera.model.enums.PluginStatus;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 插件分页查询参数。
 * @author Qinloren
 * @date 2026/12/30 14:16
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PluginPageQueryDto {

    /**
     * 插件业务Id。
     */
    @Size(max = 128, message = "插件ID长度不能超过128")
    private String pluginId;

    /**
     * 插件名称。
     */
    @Size(max = 128, message = "插件名称长度不能超过128")
    private String name;

    /**
     * 插件状态。
     */
    private PluginStatus status;

    /**
     * 是否已安装。
     */
    private Boolean installed;

    /**
     * 安装者Id。
     */
    @Positive(message = "安装者ID必须大于0")
    private Long installerId;

    /**
     * 排序字段。
     */
    @Builder.Default
    @NotBlank(message = "排序字段不能为空")
    @Pattern(
            regexp = "^(createTime|updateTime|name|pluginId)$",
            message = "不支持的排序字段"
    )
    private String sort = "createTime";

    /**
     * 排序方向。
     */
    @Builder.Default
    @NotBlank(message = "排序方向不能为空")
    @Pattern(regexp = "^(asc|desc)$", message = "不支持的排序方向")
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