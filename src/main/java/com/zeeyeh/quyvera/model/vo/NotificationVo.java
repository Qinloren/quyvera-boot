package com.zeeyeh.quyvera.model.vo;

import com.zeeyeh.quyvera.annotations.JsonId;
import com.zeeyeh.quyvera.annotations.JsonTimestamp;
import com.zeeyeh.quyvera.model.enums.NotificationTargetType;
import com.zeeyeh.quyvera.model.enums.NotificationType;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.OffsetDateTime;

/**
 * @author Qinloren
 * @date 2026/12/28 15:24
 */
@Data
@AllArgsConstructor
public class NotificationVo {

    /**
     * 通知Id
     */
    @JsonId
    private Long id;

    /**
     * 接收者Id
     */
    @JsonId
    private Long receiverId;

    /**
     * 发布者Id
     */
    @JsonId
    private Long senderId;

    /**
     * 通知类型
     */
    private NotificationType type;

    /**
     * 关联目标类型
     */
    private NotificationTargetType targetType;

    /**
     * 关联目标Id
     */
    @JsonId
    private Long targetId;

    /**
     * 关联帖子Id
     */
    @JsonId
    private Long postId;

    /**
     * 通知标题
     */
    private String title;

    /**
     * 通知内容
     */
    private String content;

    /**
     * 阅读时间
     */
    @JsonTimestamp
    private OffsetDateTime readTime;

    /**
     * 创建时间
     */
    @JsonTimestamp
    private OffsetDateTime createTime;
}
