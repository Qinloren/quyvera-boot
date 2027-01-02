package com.zeeyeh.quyvera.model.vo;

import com.zeeyeh.quyvera.annotations.JsonId;
import com.zeeyeh.quyvera.annotations.JsonTimestamp;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

/**
 * @author Qinloren
 * @date 2026/12/31 23:40
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RolePermissionVo {

    /**
     * 记录Id
     */
    @JsonId
    private Long id;

    /**
     * 角色Id
     */
    @JsonId
    private Long roleId;

    /**
     * 权限Id
     */
    @JsonId
    private Long permissionId;

    /**
     * 分配者Id
     */
    @JsonId
    private Long createBy;

    /**
     * 创建时间
     */
    @JsonTimestamp
    private OffsetDateTime createTime;
}
