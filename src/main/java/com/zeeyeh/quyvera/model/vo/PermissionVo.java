package com.zeeyeh.quyvera.model.vo;

import com.zeeyeh.quyvera.annotations.JsonId;
import com.zeeyeh.quyvera.annotations.JsonTimestamp;
import com.zeeyeh.quyvera.model.enums.PermissionSourceType;
import com.zeeyeh.quyvera.model.enums.PermissionStatus;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

/**
 * @author Qinloren
 * @date 2027/1/1 00:09
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class PermissionVo {

    /**
     * 权限Id
     */
    @JsonId
    private Long id;

    /**
     * 权限编码
     */
    private String code;

    /**
     * 权限名称
     */
    private String name;

    /**
     * 权限描述
     */
    private String description;

    /**
     * 所属业务模块
     */
    private String module;

    /**
     * 来源类型
     */
    private PermissionSourceType sourceType;

    /**
     * 来源Id
     */
    private String sourceId;

    /**
     * 权限状态
     */
    private PermissionStatus status;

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
