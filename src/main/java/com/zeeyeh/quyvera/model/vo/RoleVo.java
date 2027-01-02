package com.zeeyeh.quyvera.model.vo;

import com.zeeyeh.quyvera.annotations.JsonId;
import com.zeeyeh.quyvera.annotations.JsonTimestamp;
import com.zeeyeh.quyvera.model.enums.RoleStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

/**
 * 角色响应对象
 * @author Qinloren
 * @date 2026/12/31 23:41
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RoleVo {

    /**
     * 角色Id
     */
    @JsonId
    private Long id;

    /**
     * 角色编码
     */
    private String code;

    /**
     * 角色名称
     */
    private String name;

    /**
     * 角色描述
     */
    private String description;

    /**
     * 角色状态
     */
    private RoleStatus status;

    /**
     * 是否内置
     */
    private Boolean builtin;

    /**
     * 排序编号
     */
    private Integer sortOrder;

    /**
     * 创建时间
     */
    @JsonTimestamp
    private OffsetDateTime createTime;

    /**
     * 更新时间
     */
    @JsonTimestamp
    private OffsetDateTime updateTime;

    /**
     * 是否删除
     */
    private Boolean deleted;
}
