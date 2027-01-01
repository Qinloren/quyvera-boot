package com.zeeyeh.quyvera.model.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.OffsetDateTime;

/**
 * 角色权限关联表
 */
@TableName(value ="qy_role_permissions")
@Data
public class RolePermission implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 记录Id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 角色Id
     */
    @TableField(value = "role_id")
    private Long roleId;

    /**
     * 权限Id
     */
    @TableField(value = "permission_id")
    private Long permissionId;

    /**
     * 分配者Id
     */
    @TableField(value = "create_by")
    private Long createBy;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private OffsetDateTime createTime;
}