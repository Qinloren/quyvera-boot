package com.zeeyeh.quyvera.model.dto.user;

import com.zeeyeh.quyvera.model.dto.TimeRangeDto;
import com.zeeyeh.quyvera.model.enums.UserStatus;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 用户分页查询请求参数
 * @author Qinloren
 * @date 2027/1/2 23:03
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserPageQueryDto {

    /**
     * 综合搜索关键词
     * 支持用户名、邮箱、手机号
     */
    @Size(max = 128, message = "搜索关键词不能超过128个字符")
    private String keyword;

    /**
     * 用户状态
     */
    private UserStatus status;

    /**
     * 邮箱是否已验证
     */
    private Boolean emailVerified;

    /**
     * 注册时间范围
     */
    @Valid
    private TimeRangeDto createTimeRange;

    /**
     * 排序字段
     */
    @Builder.Default
    @NotBlank(message = "排序字段不能为空")
    @Pattern(
            regexp = "^(createTime|updateTime|lastLoginTime)$",
            message = "不支持的排序字段"
    )
    private String sort = "createTime";

    /**
     * 排序方向
     */
    @Builder.Default
    @NotBlank(message = "排序方向不能为空")
    @Pattern(
            regexp = "^(asc|desc)$",
            message = "不支持的排序方向"
    )
    private String order = "desc";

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