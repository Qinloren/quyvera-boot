package com.zeeyeh.quyvera.model.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zeeyeh.quyvera.model.enums.UserStatus;
import com.zeeyeh.quyvera.model.vo.UserVo;
import io.github.linpeilie.annotations.AutoMapper;
import lombok.Data;
import lombok.ToString;

import java.io.Serial;
import java.io.Serializable;
import java.time.OffsetDateTime;

/**
 * 用户表
 */
@AutoMapper(target = UserVo.class)
@TableName(value ="qy_users")
@Data
public class User implements Serializable {

    @Serial
    private final static long serialVersionUID = 1L;

    /**
     * 
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 
     */
    @TableField(value = "username")
    private String username;

    /**
     * 
     */
    @TableField(value = "password")
    @ToString.Exclude
    private String password;

    /**
     * 
     */
    @TableField(value = "phone")
    private String phone;

    /**
     * 
     */
    @TableField(value = "email")
    private String email;

    /** 邮箱是否已验证 */
    @TableField(value = "email_verified")
    private Boolean emailVerified;

    /**
     * 状态
     */
    @TableField(value = "status")
    private UserStatus status;

    /**
     * 注册IP
     */
    @TableField(value = "register_ip")
    private String registerIp;

    /**
     * 最后登录时间
     */
    @TableField(value = "last_login_time")
    private OffsetDateTime lastLoginTime;

    /**
     * 最后登录Ip
     */
    @TableField(value = "last_login_ip")
    private String lastLoginIp;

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
     * 认证版本
     */
    @TableField(value = "auth_version")
    private Long authVersion;

    /**
     * 是否删除
     */
    @TableField(value = "deleted")
    @TableLogic(value = "false", delval = "true")
    private Boolean deleted;
}