package com.zeeyeh.quyvera.model.domain;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.zeeyeh.quyvera.model.enums.NotificationTargetType;
import com.zeeyeh.quyvera.model.enums.NotificationType;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;
import java.time.OffsetDateTime;

/**
 * 通知表
 */
@TableName(value ="qy_notification")
@Data
public class Notification implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    /**
     * 通知Id
     */
    @TableId(value = "id")
    private Long id;

    /**
     * 接收者Id
     */
    @TableField(value = "receiver_id")
    private Long receiverId;

    /**
     * 发布者Id
     */
    @TableField(value = "sender_id")
    private Long senderId;

    /**
     * 通知类型
     */
    @TableField(value = "type")
    private NotificationType type;

    /**
     * 关联目标类型
     */
    @TableField(value = "target_type")
    private NotificationTargetType targetType;

    /**
     * 关联目标Id
     */
    @TableField(value = "target_id")
    private Long targetId;

    /**
     * 关联帖子Id
     */
    @TableField(value = "post_id")
    private Long postId;

    /**
     * 通知标题
     */
    @TableField(value = "title")
    private String title;

    /**
     * 通知内容
     */
    @TableField(value = "content")
    private String content;

    /**
     * 阅读时间
     */
    @TableField(value = "read_time")
    private OffsetDateTime readTime;

    /**
     * 创建时间
     */
    @TableField(value = "create_time")
    private OffsetDateTime createTime;
}