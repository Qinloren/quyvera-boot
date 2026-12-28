package com.zeeyeh.quyvera.service.impl;

import cn.hutool.core.lang.Snowflake;
import com.zeeyeh.quyvera.exceptions.BusinessException;
import com.zeeyeh.quyvera.model.constant.ErrorCode;
import com.zeeyeh.quyvera.model.domain.Notification;
import com.zeeyeh.quyvera.model.domain.User;
import com.zeeyeh.quyvera.model.enums.NotificationTargetType;
import com.zeeyeh.quyvera.model.enums.NotificationType;
import com.zeeyeh.quyvera.service.AnnouncementNotificationAsyncService;
import com.zeeyeh.quyvera.service.NotificationService;
import com.zeeyeh.quyvera.service.UserService;
import com.zeeyeh.quyvera.util.BusinessAsserts;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * @author Qinloren
 * @date 2026/12/28 17:19
 */
@Slf4j
@Service
public class AnnouncementNotificationAsyncServiceImpl implements AnnouncementNotificationAsyncService {

    private static final int BATCH_SIZE = 1000;
    // 防止同一个 JVM 内同一公告重复启动发送任务
    private final Set<Long> runningAnnouncements = ConcurrentHashMap.newKeySet();
    private final UserService userService;
    private final NotificationService notificationService;
    private final Snowflake snowflake;

    public AnnouncementNotificationAsyncServiceImpl(UserService userService, NotificationService notificationService, Snowflake snowflake) {
        this.userService = userService;
        this.notificationService = notificationService;
        this.snowflake = snowflake;
    }

    @Override
    @Async("announcementNotificationExecutor")
    public void sendNotification(Long announcementId, String title) {
        if (!runningAnnouncements.add(announcementId)) {
            return;
        }
        try {
            Long lastUserId = null;
            while (true) {
                List<User> users = userService.lambdaQuery()
                        .select(User::getId)
                        .gt(lastUserId != null, User::getId, lastUserId)
                        .orderByAsc(User::getId)
                        .last("LIMIT " + BATCH_SIZE)
                        .list();
                if (users.isEmpty()) {
                    break;
                }
                List<Long> userIds = users.stream()
                        .map(User::getId)
                        .toList();
                // 查询当前批次中已经收到通知的用户
                Set<Long> notifiedUserIds = notificationService.lambdaQuery()
                        .select(Notification::getReceiverId)
                        .eq(Notification::getType, NotificationType.SYSTEM)
                        .eq(Notification::getTargetType, NotificationTargetType.ANNOUNCEMENT)
                        .eq(Notification::getTargetId, announcementId)
                        .in(Notification::getReceiverId, userIds)
                        .list().stream()
                        .map(Notification::getReceiverId)
                        .collect(Collectors.toSet());
                OffsetDateTime now = OffsetDateTime.now();
                // 构建尚未收到通知的用户对应的通知
                List<Notification> notifications = new ArrayList<>();
                for (User user : users) {
                    if (notifiedUserIds.contains(user.getId())) {
                        continue;
                    }
                    Notification notification = new Notification();
                    notification.setId(snowflake.nextId());
                    notification.setReceiverId(user.getId());
                    notification.setType(NotificationType.SYSTEM);
                    notification.setTargetType(NotificationTargetType.ANNOUNCEMENT);
                    notification.setTargetId(announcementId);
                    notification.setTitle(title);
                    notification.setContent("有一条新公告发布，点击查看详情。");
                    notification.setCreateTime(now);
                    notifications.add(notification);
                }
                if (!notifications.isEmpty()) {
                    BusinessAsserts.check(!notificationService.saveBatch(notifications, BATCH_SIZE), () -> {
                        log.error("公告通知批量创建失败，公告Id: {}", announcementId);
                        return new BusinessException(ErrorCode.NOTIFICATION_ANNOUNCEMENT_BATCH_CREATE_FAILED);
                    });
                }
                lastUserId = userIds.getLast();
                log.info("公告通知批次处理完成，公告Id: {}, 批次最后用户Id: {}, 本批次大小: {}", announcementId, lastUserId, notifications.size());
            }
            log.info("公告通知发送完成, 公告Id: {}", announcementId);
        } catch (Exception e) {
            log.error("公告通知发送失败, 公告Id: {}", announcementId, e);
        } finally {
            runningAnnouncements.remove(announcementId);
        }
    }
}
