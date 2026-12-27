
package com.zeeyeh.quyvera.model.dto.plate;

import com.zeeyeh.quyvera.model.domain.Plate;
import com.zeeyeh.quyvera.model.enums.PlateStatus;
import io.github.linpeilie.annotations.AutoMapper;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 板块更新请求参数
 *
 * @author Qinloren
 * @date 2026/12/23
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@AutoMapper(target = Plate.class)
public class PlateUpdateDto {

    /**
     * 父板块ID，0表示顶级板块
     */
    @PositiveOrZero(message = "父板块ID不能小于0")
    private Long parentId;

    /**
     * 板块名称
     */
    @Size(max = 50, message = "板块名称不能超过50个字符")
    @Pattern(
            regexp = ".*\\S.*",
            message = "板块名称不能全部为空白字符"
    )
    private String name;

    /**
     * 板块描述，支持HTML
     */
    @Size(max = 10000, message = "板块描述不能超过10000个字符")
    private String description;

    /**
     * URL别名
     */
    @Size(max = 100, message = "板块Slug不能超过100个字符")
    @Pattern(
            regexp = "^[a-z0-9]+(?:-[a-z0-9]+)*$",
            message = "板块Slug只能包含小写字母、数字和连字符，且不能以连字符开头或结尾"
    )
    private String slug;

    /**
     * 图标
     */
    @Size(max = 500, message = "图标地址不能超过500个字符")
    private String icon;

    /**
     * 排序编号
     */
    @PositiveOrZero(message = "排序编号不能小于0")
    private Integer order;

    /**
     * 板块状态
     */
    private PlateStatus status;
}
