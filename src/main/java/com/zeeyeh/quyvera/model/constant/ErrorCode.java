package com.zeeyeh.quyvera.model.constant;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * 统一错误定义
 */
@Getter
@AllArgsConstructor
public enum ErrorCode {
    USERNAME_ALREADY_EXIST(31001, "用户名已被使用"),
    EMAIL_ALREADY_EXIST(31002, "邮箱已被使用"),
    PHONE_ALREADY_EXIST(31003, "手机号已被使用"),
    USER_NOT_EXIST(31004, "用户不存在"),
    USER_CREATE_FAILED(31005, "用户创建失败"),
    USER_UPDATE_FAILED(31006, "用户更新失败"),
    USER_PASSWORD_ERROR(31007, "用户密码错误"),
    USER_NOT_SUPPORT_REF(31008, "不支持的用户标识"),

    PLATE_SLUG_ALREADY_EXIST(32001, "板块别名已存在"),
    PLATE_NOT_EXIST(32002, "板块不存在"),
    PLATE_CREATE_FAILED(32003, "板块创建失败"),
    PLATE_UPDATE_FAILED(32004, "板块更新失败"),
    PLATE_DELETE_FAILED(32005, "板块删除失败"),
    PLATE_NOT_SUPPORT_REF(32006, "不支持的板块标识"),

    POST_TYPE_CODE_ALREADY_EXIST(33001, "帖子类型别名已存在"),
    POST_TYPE_NOT_EXIST(33002, "帖子类型不存在"),
    POST_TYPE_CREATE_FAILED(33003, "帖子类型创建失败"),
    POST_TYPE_UPDATE_FAILED(33004, "帖子类型更新失败"),
    POST_TYPE_DELETE_FAILED(33005, "帖子类型删除失败"),
    POST_TYPE_NOT_SUPPORT_REF(33006, "不支持的帖子类型标识"),
    POST_TYPE_ENABLE_FAILED(33007, "帖子类型启用失败"),
    POST_TYPE_DISABLE_FAILED(33008, "帖子类型禁用失败"),

    POST_NOT_EXIST(34001, "帖子不存在"),
    POST_CREATE_FAILED(34002, "帖子创建失败"),
    POST_PUBLISH_FAILED(34005, "帖子发布失败"),
    POST_UPDATE_FAILED(34003, "帖子更新失败"),
    POST_DELETE_FAILED(34004, "帖子删除失败"),
    POST_STATUS_UPDATE_FAILED(34006, "帖子状态更新失败"),
    ;
    private final Integer code;
    private final String key;
}
