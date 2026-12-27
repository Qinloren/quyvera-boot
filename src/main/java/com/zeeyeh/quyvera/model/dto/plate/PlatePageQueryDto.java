
package com.zeeyeh.quyvera.model.dto.plate;

import com.zeeyeh.quyvera.model.dto.TimeRangeDto;
import com.zeeyeh.quyvera.model.enums.PlateStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 板块分页查询参数
 *
 * @author Qinloren
 * @date 2026/12/23
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PlatePageQueryDto {

    /**
     * 父板块ID，0表示顶级板块
     */
    @PositiveOrZero(message = "父板块ID不能小于0")
    private Long parentId;

    /**
     * 板块名称
     */
    @Size(max = 50, message = "板块名称不能超过50个字符")
    private String name;

    /**
     * 板块状态
     */
    private PlateStatus status;

    /**
     * 创建时间
     */
    @Valid
    private TimeRangeDto createTime;

    /**
     * 更新时间
     */
    @Valid
    private TimeRangeDto updateTime;

    /**
     * 排序字段
     */
    @Builder.Default
    @NotBlank(message = "排序字段不能为空")
    @Pattern(
            regexp = "^(createTime|updateTime|name|sortOrder|postCount|viewCount)$",
            message = "不支持的排序字段"
    )
    private String sort = "createTime";

    /**
     * 页码
     */
    @Builder.Default
    @Min(value = 1, message = "页码必须大于0")
    private long pageNumber = 1;

    /**
     * 每页大小
     */
    @Builder.Default
    @Min(value = 1, message = "每页大小至少为1")
    @Max(value = 100, message = "每页大小不能超过100")
    private long pageSize = 10;
}
