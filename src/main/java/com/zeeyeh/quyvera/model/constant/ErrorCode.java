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
    PLATE_LAST_POST_UPDATE_FAILED(32007, "板块最后帖子更新失败"),

    POST_TYPE_CODE_ALREADY_EXIST(33001, "帖子类型别名已存在"),
    POST_TYPE_NOT_EXIST(33002, "帖子类型不存在"),
    POST_TYPE_CREATE_FAILED(33003, "帖子类型创建失败"),
    POST_TYPE_UPDATE_FAILED(33004, "帖子类型更新失败"),
    POST_TYPE_DELETE_FAILED(33005, "帖子类型删除失败"),
    POST_TYPE_NOT_SUPPORT_REF(33006, "不支持的帖子类型标识"),
    POST_TYPE_ENABLE_FAILED(33007, "帖子类型启用失败"),
    POST_TYPE_DISABLE_FAILED(33008, "帖子类型禁用失败"),
    POST_INVALID_AUDIT_STATUS(33009, "帖子当前不处于待审核状态"),
    POST_AUDIT_COLLECTION_EMPTY(33010, "请选择需要审核的帖子"),

    POST_NOT_EXIST(34001, "帖子不存在"),
    POST_CREATE_FAILED(34002, "帖子创建失败"),
    POST_PUBLISH_FAILED(34005, "帖子发布失败"),
    POST_UPDATE_FAILED(34003, "帖子更新失败"),
    POST_DELETE_FAILED(34004, "帖子删除失败"),
    POST_STATUS_UPDATE_FAILED(34006, "帖子状态更新失败"),

    COMMENT_NOT_EXIST(35001, "评论不存在"),
    COMMENT_CREATE_FAILED(35002, "评论创建失败"),
    COMMENT_PUBLISH_FAILED(35003, "评论发布失败"),
    COMMENT_UPDATE_FAILED(35004, "评论更新失败"),
    COMMENT_DELETE_FAILED(35005, "评论删除失败"),
    COMMENT_INVALID_AUDIT_STATUS(35006, "审核状态不合法"),
    COMMENT_AUDIT_NOT_SUPPORT(35007, "评论当前不处于待审核状态"),
    COMMENT_AUDIT_COLLECTION_EMPTY(35008, "请选择需要审核的评论"),

    ANNOUNCEMENT_NOT_EXIST(36001, "公告不存在"),
    ANNOUNCEMENT_CREATE_FAILED(36002, "公告创建失败"),
    ANNOUNCEMENT_UPDATE_FAILED(36003, "公告更新失败"),
    ANNOUNCEMENT_DELETE_FAILED(36004, "公告删除失败"),
    ANNOUNCEMENT_WITHDRAW_FAILED(36005, "公告撤回失败"),
    ANNOUNCEMENT_CURRENT_STATUS_NOT_SUPPORT(36006, "公告当前状态不支持此操作"),
    ANNOUNCEMENT_ALREADY_PUBLISHED(36007, "公告已发布不能重复发布"),
    ANNOUNCEMENT_PUBLISH_FAILED(36008, "公告发布失败"),

    NOTIFICATION_NOT_EXIST(37001, "通知不存在"),
    NOTIFICATION_CREATE_FAILED(37002, "通知创建失败"),
    NOTIFICATION_READ_FAILED(37005, "通知阅读失败"),
    NOTIFICATION_MARK_ALL_READ_FAILED(37006, "通知标记已读失败"),
    NOTIFICATION_ANNOUNCEMENT_BATCH_CREATE_FAILED(36009, "通过通知批量创建失败"),

    REPORT_NOT_EXIST(38001, "举报记录不存在"),
    REPORT_CREATE_FAILED(38002, "举报提交失败"),
    REPORT_INVALID_TARGET(38003, "举报目标不合法或不存在"),
    REPORT_DUPLICATE_PENDING(38004, "该举报已经提交，请勿重复举报"),
    REPORT_CANNOT_REPORT_SELF(38005, "不能举报自己"),
    REPORT_OTHER_REASON_REQUIRED(38006, "其他举报原因必须填写补充说明"),
    REPORT_INVALID_HANDLE_STATUS(38007, "不支持的举报处理状态"),
    REPORT_ALREADY_HANDLED(38008, "该举报已经处理，不能重复审核"),
    REPORT_HANDLE_CONFLICT(38009, "该举报已经被其他管理员处理"),
    ;
    private final Integer code;
    private final String key;
}
