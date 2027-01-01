package com.zeeyeh.quyvera.model.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zeeyeh.quyvera.model.enums.PermissionSourceType;
import com.zeeyeh.quyvera.model.enums.PermissionStatus;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.OffsetDateTime;

/**
 * 权限表
 */
@TableName(value ="qy_permission")
@Data
public class Permission implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 权限Id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 权限编码
     */
    @TableField(value = "code")
    private String code;

    /**
     * 权限名称
     */
    @TableField(value = "name")
    private String name;

    /**
     * 权限描述
     */
    @TableField(value = "description")
    private String description;

    /**
     * 所属业务模块
     */
    @TableField(value = "module")
    private String module;

    /**
     * 来源类型
     */
    @TableField(value = "source_type")
    private PermissionSourceType sourceType;

    /**
     * 来源Id
     */
    @TableField(value = "source_id")
    private String sourceId;

    /**
     * 权限状态
     */
    @TableField(value = "status")
    private PermissionStatus status;

    /**
     * 排序编号
     */
    @TableField(value = "sort_order")
    private Integer sortOrder;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private OffsetDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(value = "update_time")
    private OffsetDateTime updateTime;

    /**
     * 是否删除
     */
    @TableField(value = "deleted")
    @TableLogic(value = "false", delval = "true")
    private Boolean deleted;
}