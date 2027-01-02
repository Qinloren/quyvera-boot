package com.zeeyeh.quyvera.model.vo;

import com.zeeyeh.quyvera.annotations.JsonId;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

/**
 * 用户角色关联响应对象
 * @author Qinloren
 * @date 2026/12/31 23:40
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserRoleVo {

    /**
     * 记录Id
     */
    @JsonId
    private Long id;

    /**
     * 用户Id
     */
    @JsonId
    private Long userId;

    /**
     * 角色Id
     */
    @JsonId
    private Long roleId;

    /**
     * 分配者Id
     */
    @JsonId
    private Long createBy;

    /**
     * 创建时间
     */
    private Date createTime;
}
