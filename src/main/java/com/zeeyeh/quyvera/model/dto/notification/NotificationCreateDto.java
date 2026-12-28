package com.zeeyeh.quyvera.model.dto.notification;

import com.zeeyeh.quyvera.model.enums.NotificationTargetType;
import com.zeeyeh.quyvera.model.enums.NotificationType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 通知创建参数
 * @author Qinloren
 * @date 2026/12/28 15:27
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class NotificationCreateDto {

    /**
     * 接收者Id
     */
    @NotNull(message = "接收者Id不能为空")
    @Positive(message = "接收者Id必须大于0")
    private Long receiverId;

    /**
     * 发送者Id（系统通知允许为空）
     */
    @Positive(message = "发送者Id必须大于0")
    private Long senderId;

    /**
     * 通知类型
     */
    @NotNull(message = "通知类型不能为空")
    private NotificationType type;

    /**
     * 关联目标类型
     */
    private NotificationTargetType targetType;

    /**
     * 关联目标Id
     */
    @Positive(message = "关联目标Id必须大于0")
    private Long targetId;

    /**
     * 关联帖子Id
     */
    @Positive(message = "关联帖子Id必须大于0")
    private Long postId;

    /**
     * 通知标题
     */
    @NotBlank(message = "通知标题不能为空")
    @Size(max = 100, message = "通知标题不能超过100个字符")
    private String title;

    /**
     * 通知内容
     */
    @NotBlank(message = "通知内容不能为空")
    private String content;
}
